package command;

import command.*;
import chainofresponsibility.*;
import java.time.LocalDateTime;
public class SchedulePickupCmd implements DispatchCommand {
    private final PickupRecord pickup;
    private final LocalDateTime newTime;
    private LocalDateTime oldTime;
    private PickupRecord.PickupStatus oldStatus;
    private boolean executed;
    public SchedulePickupCmd(PickupRecord pickup, LocalDateTime newTime) {
        if (pickup == null || newTime == null) {
            throw new IllegalArgumentException("Pickup and time are required.");
        }
        this.pickup = pickup;
        this.newTime = newTime;
    }
    @Override
    public void execute() {
        if (pickup.getStatus() != null) {
            throw new IllegalStateException("Pickup is already scheduled.");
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
        return "Schedule pickup for shipment " + pickup.getShipment().getId();
    }
}