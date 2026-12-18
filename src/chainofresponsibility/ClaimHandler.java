package chainofresponsibility;

import command.*;
import chainofresponsibility.*;
public abstract class ClaimHandler {
    private ClaimHandler successor;
    private String lastFailureReason;

    public ClaimHandler setNext(ClaimHandler next) {
        this.successor = next;
        return next;
    }

    public final boolean handle(ClaimRequest request) {
        lastFailureReason = null;
        if (!canHandle(request)) {
            return false;
        }
        if (successor != null) {
            boolean ok = successor.handle(request);
            if (!ok) {
                this.lastFailureReason = successor.getLastFailureReason();
            }
            return ok;
        }
        return true;
    }

    protected boolean fail(String reason) {
        this.lastFailureReason = reason;
        System.out.println(reason);
        return false;
    }

    public String getLastFailureReason() {
        return lastFailureReason;
    }

    protected abstract boolean canHandle(ClaimRequest request);
}