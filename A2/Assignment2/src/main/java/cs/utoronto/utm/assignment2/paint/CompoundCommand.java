package cs.utoronto.utm.assignment2.paint;

import java.util.List;

/** Several related model changes that undo and redo as one action. */
public final class CompoundCommand implements Command {
    private final List<Command> commands;

    public CompoundCommand(List<Command> commands) { this.commands = List.copyOf(commands); }

    @Override
    public void execute() { for (Command command : commands) { command.execute(); } }

    @Override
    public void undo() {
        for (int i = commands.size() - 1; i >= 0; i--) { commands.get(i).undo(); }
    }
}
