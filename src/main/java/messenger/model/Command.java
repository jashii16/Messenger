package messenger.model;

import java.util.Collections;
import java.util.List;

public final class Command {
    private final String name;
    private final List<String> args;

    public Command(String name, List<String> args) {
        this.name = name == null ? "" : name.toUpperCase();
        this.args = args == null
                ? Collections.emptyList()
                : List.copyOf(args);
    }

    public String getName() {
        return name;
    }

    public List<String> getArgs() {
        return args;
    }

    public String getArg(int index) {
        return args.get(index);
    }
}