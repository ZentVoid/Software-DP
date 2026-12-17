package member2.lifecycle;
import shared.ShipmentStatus;
public class OutForDeliveryState implements ShipmentState {
    private final ShipmentContext context;
    public OutForDeliveryState(ShipmentContext context) {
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
        context.rejectTransition("outForDelivery");
    }
    @Override
    public void deliver(ShipmentContext context) {
        context.transitionTo(ShipmentStatus.DELIVERED, "Recipient Address", "Shipment delivered successfully.", false);
    }
    @Override
    public void reportException(ShipmentContext context) {
        context.transitionTo(ShipmentStatus.EXCEPTION, "Recipient Address", "Delivery attempt failed.", true);
    }
    @Override
    public void returnShipment(ShipmentContext context) {
        context.rejectTransition("returnShipment");
    }
    @Override
    public String getStateName() {
        return "OUT_FOR_DELIVERY";
    }
}