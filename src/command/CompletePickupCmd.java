package command;

import command.*;
import chainofresponsibility.*;
import state.ShipmentContext;
import observer.TrackingSubject;
import model.ShipmentStatus;
import model.TrackingEvent;
import java.time.LocalDateTime;
public class CompletePickupCmd implements DispatchCommand {
    private final PickupRecord pickup;
    private final ShipmentContext context;
    private final TrackingSubject subject;
    private boolean executed;
    public CompletePickupCmd(PickupRecord pickup, ShipmentContext context, TrackingSubject subject) {
        if (pickup == null) {
            throw new IllegalArgumentException("Pickup cannot be null.");
        }
        if (context == null || subject == null) {
            throw new IllegalArgumentException("Shipment context and tracking subject are required.");
        }
        if (pickup.getShipment() != context.getShipment()) {
            throw new IllegalArgumentException("Pickup and shipment context do not match.");
        }
        this.pickup = pickup;
        this.context = context;
        this.subject = subject;
    }
    // Compatibility constructor for existing standalone tests.
    public CompletePickupCmd(PickupRecord pickup, ShipmentContext context) {
        this(pickup, context, createSubject(pickup, context));
    }
    private static TrackingSubject createSubject(PickupRecord pickup, ShipmentContext context) {
        if (pickup == null || context == null) {
            throw new IllegalArgumentException("Pickup and shipment context are required.");
        }
        TrackingSubject subject = new TrackingSubject(pickup.getShipment());
        subject.attach(new observer.CustomerNotificationObserver("Recipient of " + pickup.getShipment().getId()
        ));
        subject.attach(new observer.MerchantNotificationObserver(pickup.getShipment().getMerchantId()));
        return subject;
    }
    @Override
    public void execute() {
        if (executed) {
            throw new IllegalStateException("Command has already been executed.");
        }
        if (pickup.getStatus() != PickupRecord.PickupStatus.CONFIRMED) {
            throw new IllegalStateException("Only confirmed pickups can be completed.");
        }
        if (context.getCurrentStatus() != ShipmentStatus.RESERVED) {
            throw new IllegalStateException("Shipment must be RESERVED before pickup completion.");
        }
        TrackingEvent event = new TrackingEvent(LocalDateTime.now(), ShipmentStatus.PICKED_UP, "Pickup Location", "Shipment has been picked up successfully.", false);
        subject.publishValidatedUpdate(event, context);
        executed = true;
    }
    @Override
    public void undo() {
        if (!executed) {
            throw new IllegalStateException("Command was not executed.");
        }
        if (context.getCurrentStatus() != ShipmentStatus.PICKED_UP) {
            throw new IllegalStateException("Cannot undo pickup because shipment state has changed.");
        }

        context.undoPickUp();
        executed = false;
    }
    @Override
    public String getDescription() {
        return "Complete pickup for shipment " + pickup.getShipment().getId();
    }
}
