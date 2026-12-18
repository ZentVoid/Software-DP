package command;

import command.*;
import chainofresponsibility.*;
import java.time.LocalDateTime;
public class ReschedulePickupCmd implements DispatchCommand {
    private final PickupRecord pickup;
    private final LocalDateTime newTime;
    private LocalDateTime oldTime;
    private PickupRecord.PickupStatus oldStatus;
    private boolean executed;
    public ReschedulePickupCmd(PickupRecord pickup, LocalDateTime newTime) {
        if (pickup == null || newTime == null) {
            throw new IllegalArgumentException("Pickup and new time are required.");
        }
        this.pickup = pickup;
        this.newTime = newTime;
    }
    @Override
    public void execute() {
        if (executed) {
            throw new IllegalStateException("Command has already been executed.");
        }
        if (pickup.getStatus() == null || pickup.getStatus() == PickupRecord.PickupStatus.CANCELLED) {
            throw new IllegalStateException("Only active pickups can be rescheduled.");
        }
        oldTime = pickup.getScheduledTime();
        oldStatus = pickup.getStatus();
        pickup.setScheduledTime(newTime);
        pickup.setStatus(PickupRecord.PickupStatus.SCHEDULED);
        executed = true;
    }
    @Override
    public void undo() {
        if (!executed) {
            throw new IllegalStateException("Command was not executed.");
        }
        pickup.setScheduledTime(oldTime);
        pickup.setStatus(oldStatus);
        executed = false;
    }
    @Override
    public String getDescription() {
        return "Reschedule pickup for shipment " + pickup.getShipment().getId();
    }
}