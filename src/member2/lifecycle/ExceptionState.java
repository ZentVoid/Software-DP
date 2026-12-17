package member2.lifecycle;
import shared.ShipmentStatus;
//hna elshohna waghet moshkela lakn msh beldarora 3amleyt elshahn khelst f hnkmel elshahn b3d ma nehl elmoshkela aw nerg3 elshohna
public class ExceptionState implements ShipmentState {
    private final ShipmentContext context;
    public ExceptionState(ShipmentContext context) {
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
    //3lshan kda brg3 le IN_TRANSIT b3d ma ahel elmoshkela
    public void startTransit(ShipmentContext context) {
        context.transitionTo(ShipmentStatus.IN_TRANSIT, "Carrier Hub", "Exception resolved. Shipment resumed transit.", false);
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
        context.transitionTo(ShipmentStatus.RETURNED, "Return Facility", "Shipment returned to sender.", false);
    }
    @Override
    public String getStateName() {
        return "EXCEPTION";
    }
}