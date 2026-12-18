package chainofresponsibility;

import command.*;
import chainofresponsibility.*;
public abstract class DispatchValidationHandler {
    private DispatchValidationHandler successor;
    private String lastFailureReason;

    public DispatchValidationHandler setNext(DispatchValidationHandler next) {
        this.successor = next;
        return next;
    }

    public final boolean handle(PickupRecord pickup) {
        lastFailureReason = null;
        if (!canHandle(pickup)) {
            return false;
        }
        if (successor != null) {
            boolean ok = successor.handle(pickup);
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

    protected abstract boolean canHandle(PickupRecord pickup);
}