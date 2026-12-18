package command;

import command.*;
import chainofresponsibility.*;
//Before execute():--->Status = SCHEDULED
//After execute():--->Status = CONFIRMED
//lw 3amlna UNDO After undo():Status = SCHEDULED
public class ConfirmPickupCmd implements DispatchCommand {
    private final PickupRecord pickup;
    private PickupRecord.PickupStatus oldStatus;
    private boolean executed;
    public ConfirmPickupCmd(PickupRecord pickup) {
        if (pickup == null) {
            throw new IllegalArgumentException("Pickup cannot be null.");
        }
        this.pickup = pickup;
    }
    @Override
    public void execute() {
        if (pickup.getStatus() != PickupRecord.PickupStatus.SCHEDULED) {
            throw new IllegalStateException("Only scheduled pickups can be confirmed.");
        }
        oldStatus = pickup.getStatus();
        pickup.setStatus(PickupRecord.PickupStatus.CONFIRMED);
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
        return "Confirm pickup for shipment " + pickup.getShipment().getId();
    }
}