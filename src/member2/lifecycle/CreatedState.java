package member2.lifecycle;
import shared.ShipmentStatus;
public class CreatedState implements ShipmentState {
    private final ShipmentContext context;
    public CreatedState(ShipmentContext context) {
        this.context = context;
    }
    @Override
    public void reserve(ShipmentContext context) {
        context.transitionTo(ShipmentStatus.RESERVED, "Origin", "Shipment reserved successfully.", false);
    }
    @Override
    public void pickUp(ShipmentContext context) {
        context.rejectTransition("pickUp");
    }
    @Override
    public void startTransit(ShipmentContext context) {
        context.rejectTransition("startTransit");
    }
    @Override
    public void outForDelivery(ShipmentContext context) {
        context.rejectTransition("outForDelivery");
    }
    @Override
    public void deliver(ShipmentContext context) {
        context.rejectTransition("deliver");
    }
    @Override
    public void reportException(ShipmentContext context) {
        context.transitionTo(ShipmentStatus.EXCEPTION, "Origin", "An exception occurred before pickup.", true);
    }
    @Override
    public void returnShipment(ShipmentContext context) {
        context.rejectTransition("returnShipment");
    }
    @Override
    public String getStateName() {
        return "CREATED";
    }
}