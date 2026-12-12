import messenger.db.Database;
import messenger.model.MessageDao;
import messenger.model.UserDao;
import messenger.server.ChatServer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

class ManyClientsTest {
    private static final int PORT = 5555;
    private static final int CLIENT_COUNT = 10;
    private static final int MESSAGES_PER_CLIENT = 100;
    private static final int EXPECTED_TOTAL = CLIENT_COUNT * MESSAGES_PER_CLIENT;

    private Database db;
    private UserDao userDao;
    private MessageDao messageDao;

    @BeforeEach
    void setUp() throws SQLException {
        db = new Database("messenger_test");
        userDao = new UserDao(db);
        messageDao = new MessageDao(db);

        try (Connection conn = db.getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate("delete from messages");
            st.executeUpdate("delete from users");
            st.executeUpdate("delete from rooms where name <> 'general'");
        }
    }

    @Test
    void tenClientsEachSend100MessagesConcurrently() {
        assertTimeoutPreemptively(Duration.ofSeconds(10), () -> {
            Thread serverThread = new Thread(() -> {
                try {
                    new ChatServer(PORT, db).start();
                } catch (Exception ignored) {
                }
            });
            serverThread.setDaemon(true);
            serverThread.start();

            Thread.sleep(300);

            List<Socket> sockets = new ArrayList<>();
            List<BufferedReader> readers = new ArrayList<>();
            List<PrintWriter> writers = new ArrayList<>();

            try {
                for (int i = 0; i < CLIENT_COUNT; i++) {
                    String username = "user" + i;
                    String password = "pw" + i;
                    userDao.register(username, password);

                    Socket socket = new Socket("localhost", PORT);
                    BufferedReader in = new BufferedReader(
                            new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                    PrintWriter out = new PrintWriter(
                            new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

                    out.println("login " + username + " " + password);
                    in.readLine();

                    sockets.add(socket);
                    readers.add(in);
                    writers.add(out);
                }

                ExecutorService pool = Executors.newFixedThreadPool(CLIENT_COUNT);
                List<Callable<List<String>>> readerTasks = new ArrayList<>();
                List<Runnable> writerTasks = new ArrayList<>();

                for (int i = 0; i < CLIENT_COUNT; i++) {
                    final int idx = i;
                    readerTasks.add(() -> {
                        List<String> msgLines = new ArrayList<>();
                        BufferedReader in = readers.get(idx);
                        while (msgLines.size() < EXPECTED_TOTAL) {
                            String line = in.readLine();
                            if (line == null) {
                                break;
                            }
                            if (line.startsWith("msg ")) {
                                msgLines.add(line);
                            }
                        }
                        return msgLines;
                    });

                    writerTasks.add(() -> {
                        PrintWriter out = writers.get(idx);
                        for (int m = 0; m < MESSAGES_PER_CLIENT; m++) {
                            out.println("msg hello_" + idx + "_" + m);
                        }
                    });
                }

                List<Future<List<String>>> receivedFutures = new ArrayList<>();
                for (Callable<List<String>> task : readerTasks) {
                    receivedFutures.add(pool.submit(task));
                }

                for (Runnable wTask : writerTasks) {
                    pool.submit(wTask);
                }

                for (Future<List<String>> future : receivedFutures) {
                    List<String> received = future.get();
                    assertEquals(EXPECTED_TOTAL, received.size());
                }

                pool.shutdown();

                assertEquals(EXPECTED_TOTAL, messageDao.count());
            } finally {
                for (PrintWriter out : writers) {
                    out.println("quit");
                }
                for (Socket s : sockets) {
                    try {
                        s.close();
                    } catch (Exception ignored) {
                    }
                }
            }
        });
    }
}