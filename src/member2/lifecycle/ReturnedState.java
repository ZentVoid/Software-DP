package member2.lifecycle;
public class ReturnedState implements ShipmentState {
    private final ShipmentContext context;
    public ReturnedState(ShipmentContext context) {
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
        context.rejectTransition("deliver");
    }
    @Override
    public void reportException(ShipmentContext context) {
        context.rejectTransition("reportException");
    }
    @Override
    public void returnShipment(ShipmentContext context) {
        context.rejectTransition("returnShipment");
    }
    @Override
    public String getStateName() {
        return "RETURNED";
    }
}