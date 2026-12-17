package member2.lifecycle;
import shared.ShipmentStatus;
public class ReservedState implements ShipmentState {
    private final ShipmentContext context;
    public ReservedState(ShipmentContext context) {
        this.context = context;
    }
    @Override
    public void reserve(ShipmentContext context) {
        context.rejectTransition("reserve");
    }
    @Override
    public void pickUp(ShipmentContext context) {
        context.transitionTo(ShipmentStatus.PICKED_UP, "Origin", "Shipment picked up by the carrier.", false);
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
        context.transitionTo(ShipmentStatus.EXCEPTION, "Origin", "An exception occurred during pickup preparation.", true);
    }
    @Override
    public void returnShipment(ShipmentContext context) {
        context.rejectTransition("returnShipment");
    }
    @Override
    public String getStateName() {
        return "RESERVED";
    }
}