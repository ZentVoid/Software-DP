package member2.lifecycle;
import shared.ShipmentStatus;
public class InTransitState implements ShipmentState {
    private final ShipmentContext context;
    public InTransitState(ShipmentContext context) {
        this.context = context;
    }
    @Override
    public void reserve(ShipmentContext context) {
        context.rejectTransition("reserve");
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
        context.transitionTo(ShipmentStatus.OUT_FOR_DELIVERY, "Destination Hub", "Shipment is out for final delivery.", false);
    }
    @Override
    public void deliver(ShipmentContext context) {
        context.rejectTransition("deliver");
    }
    @Override
    public void reportException(ShipmentContext context) {
        context.transitionTo(ShipmentStatus.EXCEPTION, "Transit Hub", "An exception occurred during transit.", true);
    }
    @Override
    public void returnShipment(ShipmentContext context) {
        context.rejectTransition("returnShipment");
    }
    @Override
    public String getStateName() {
        return "IN_TRANSIT";
    }
}