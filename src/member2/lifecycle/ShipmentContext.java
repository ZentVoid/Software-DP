package member2.lifecycle;
import shared.Shipment;
import shared.ShipmentStatus;
import shared.TrackingEvent;
import java.time.LocalDateTime;
public class ShipmentContext {
    private final Shipment shipment;
    private ShipmentState currentState;
    private TrackingEvent pendingTrackingEvent;//3lshan a aSave mo'ktn blstate elly gaya mn elAdapter lha ma ashof hal approve elnext wla la
    public ShipmentContext(Shipment shipment) {
        if (shipment == null) {//3lshan kda elobject msh byshawer 3la haga w da y3mel runtime error
            throw new IllegalArgumentException("Shipment cannot be null.");
        }
        this.shipment = shipment;
        this.currentState = StateMapper.fromStatus(shipment.getStatus(), this);//hat halet elshohna w ab3tha llstateMapper w howa yehaded elstate elmonasba w b3den yekhazenfa fe elcurrent
    }
    public Shipment getShipment() {return shipment;}
    public ShipmentState getCurrentState() {return currentState;}//state object
    public ShipmentStatus getCurrentStatus() {return shipment.getStatus();}//elstatus elmaktoba gowa elshohna nfsha
    //b3d kda bb3t eltalb ll currentState w hya tehaded hal da masmoh wla la
    public void reserve() {currentState.reserve(this);}
    public void pickUp() {currentState.pickUp(this);}
    public void startTransit() {currentState.startTransit(this);}
    public void undoPickUp() {currentState.undoPickUp(this);}
    public void outForDelivery() {currentState.outForDelivery(this);}
    public void deliver() {currentState.deliver(this);}
    public void reportException() {currentState.reportException(this);}
    public void returnShipment() {currentState.returnShipment(this);}
    //bast2bl eltracking event elgy mn elAdapter w ab3to llstate el7alya 3lshan tet2aked en eltransition masmo7
    public void applyTrackingEvent(TrackingEvent event) {
        if (event == null || event.getStatus() == null) {
            throw new IllegalArgumentException("Tracking event and status are required.");
        }
        if (pendingTrackingEvent != null) {//3lshan nmn3 an yekoun fe aktr mn event fe nfs elwa't
            throw new IllegalStateException("Another tracking event is already being processed.");
        }
        pendingTrackingEvent = event;
        try {
            switch (event.getStatus()) {
                case RESERVED:
                    currentState.reserve(this);
                    break;
                case PICKED_UP:
                    currentState.pickUp(this);
                    break;
                case IN_TRANSIT:
                    currentState.startTransit(this);
                    break;
                case OUT_FOR_DELIVERY:
                    currentState.outForDelivery(this);
                    break;
                case DELIVERED:
                    currentState.deliver(this);
                    break;
                case EXCEPTION:
                    currentState.reportException(this);
                    break;
                case RETURNED:
                    currentState.returnShipment(this);
                    break;
                case CREATED:
                    throw new IllegalStateException("Tracking event cannot move shipment back to CREATED.");
            }
        } finally {
            pendingTrackingEvent = null;
        }
    }
    //lma yehsl action gded gheir elstate
    void transitionTo(ShipmentStatus newStatus, String location, String message, boolean exception) {
        TrackingEvent event;
        if (pendingTrackingEvent != null) {
            if (pendingTrackingEvent.getStatus() != newStatus) {
                throw new IllegalStateException("Tracking event status does not match the transition.");
            }
            event = pendingTrackingEvent;//bast5dem nafs elevent elgy mn elAdapter 3lshan ma5sresh eldata elasleya
        } else {
            event = new TrackingEvent(LocalDateTime.now(), newStatus, location, message, exception);
        }
        shipment.addTrackingEvent(event);
        currentState = StateMapper.fromStatus(newStatus, this);
    }
    //3lshan a Reject ay operation msh masmoh leha fe elstate dy
    void rejectTransition(String operation) {
        throw new IllegalStateException("Cannot perform '" + operation + "' while shipment is in state: " + currentState.getStateName());
    }
}
