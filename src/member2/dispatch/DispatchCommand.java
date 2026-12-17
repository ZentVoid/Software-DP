package member2.dispatch;
public interface DispatchCommand {
    void execute();
    void undo();
    String getDescription();
}
