package command;

import command.*;
import chainofresponsibility.*;
public class CancelPickupCmd implements DispatchCommand {
    private final PickupRecord pickup;
    private PickupRecord.PickupStatus oldStatus;
    private boolean executed;
    public CancelPickupCmd(PickupRecord pickup) {
        if (pickup == null) {
            throw new IllegalArgumentException("Pickup cannot be null.");
        }
        this.pickup = pickup;
    }
    @Override
    public void execute() {
        if (executed) {
            throw new IllegalStateException("Command has already been executed.");
        }
        if (pickup.getStatus() == null || pickup.getStatus() == PickupRecord.PickupStatus.CANCELLED) {
            throw new IllegalStateException("No active pickup to cancel.");
        }
        oldStatus = pickup.getStatus();
        pickup.setStatus(PickupRecord.PickupStatus.CANCELLED);
        executed = true;
    }
    @Override
    public void undo() {
        if (!executed) {
            throw new IllegalStateException("Command was not executed.");
        }
        pickup.setStatus(oldStatus);
        executed = false;
    }
    @Override
    public String getDescription() {
        return "Cancel pickup for shipment " + pickup.getShipment().getId();
    }
}