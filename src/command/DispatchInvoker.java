package command;

import command.*;
import chainofresponsibility.*;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
public class DispatchInvoker {
    private final Deque<DispatchCommand> undoStack = new ArrayDeque<>();//stack 3lshan elUNDO lazm yhsl blreverse
    private final List<String> auditLog = new ArrayList<>();
    public void executeCommand(DispatchCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("Command cannot be null.");
        }
        command.execute();
        undoStack.push(command);
        auditLog.add(LocalDateTime.now() + " | EXECUTED | " + command.getDescription());
    }
    public void undoLastCommand() {
        if (undoStack.isEmpty()) {
            System.out.println("Nothing to undo.");
            return;
        }
        DispatchCommand command = undoStack.peek();
        command.undo();//lazm yekoun ynf3 elUNDO elawel 3lshan b3d kda ashelo
        undoStack.pop();
        auditLog.add(LocalDateTime.now() + " | UNDONE | " + command.getDescription());
    }
    public List<String> getAuditLog() {
        return new ArrayList<>(auditLog);
    }
    public int getUndoCount() {
        return undoStack.size();
    }
}