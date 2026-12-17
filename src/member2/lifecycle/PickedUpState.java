package member2.lifecycle;
import shared.ShipmentStatus;
public class PickedUpState implements ShipmentState {
    private final ShipmentContext context;
    public PickedUpState(ShipmentContext context) {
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
    public void startTransit(ShipmentContext context) {context.transitionTo(ShipmentStatus.IN_TRANSIT, "Carrier Hub", "Shipment has started transit.", false);}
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
        context.transitionTo(ShipmentStatus.EXCEPTION, "Carrier Hub", "An exception occurred after pickup.", true);}
    @Override
    public void returnShipment(ShipmentContext context) {
        context.rejectTransition("returnShipment");
    }
    @Override
    public void undoPickUp(ShipmentContext context) {context.transitionTo(ShipmentStatus.RESERVED, "Carrier Hub", "Pickup completion was undone. Shipment returned to RESERVED.", false);}
    @Override
    public String getStateName() {
        return "PICKED_UP";
    }
}