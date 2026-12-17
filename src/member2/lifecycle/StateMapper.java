package member2.lifecycle;
import shared.ShipmentStatus;
public class StateMapper {//badl ma afdl a3mel new CreatedState() aw new DeliveredState() fe kza makan
    public static ShipmentState fromStatus(ShipmentStatus status, ShipmentContext context) {
        switch (status) {
            case CREATED:
                return new CreatedState(context);
            case RESERVED:
                return new ReservedState(context);
            case PICKED_UP:
                return new PickedUpState(context);
            case IN_TRANSIT:
                return new InTransitState(context);
            case OUT_FOR_DELIVERY:
                return new OutForDeliveryState(context);
            case DELIVERED:
                return new DeliveredState(context);
            case EXCEPTION:
                return new ExceptionState(context);
            case RETURNED:
                return new ReturnedState(context);
            default:
                throw new IllegalArgumentException("Unknown shipment status: " + status);
        }
    }
}