package command;

import command.*;
import chainofresponsibility.*;
public interface DispatchCommand {
    void execute();
    void undo();
    String getDescription();
}
