package member2.observer;
import member2.lifecycle.ShipmentContext;
import shared.TrackingEvent;
import shared.Shipment;
import java.util.ArrayList;
import java.util.List;
public class TrackingSubject {
    private final Shipment shipment;
    private final List<TrackingObserver> observers = new ArrayList<>();
    public TrackingSubject(Shipment shipment) {
        if (shipment == null) {
            throw new IllegalArgumentException("Shipment cannot be null.");
        }
        this.shipment = shipment;
    }
    public void attach(TrackingObserver observer) {//lw 3ayz ysubscribe
        if (observer == null) {
            throw new IllegalArgumentException("Observer cannot be null.");
        }
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }
    public void detach(TrackingObserver observer) {
        observers.remove(observer);
    }
    public void publishUpdate(TrackingEvent event) {
        if (event == null) {
            throw new IllegalArgumentException("Tracking event cannot be null.");
        }
        shipment.addTrackingEvent(event);
        notifyObservers(event);
    }
    //b3at elevent lelState awel w law eltransition ng7 yb3at notifications
    public void publishValidatedUpdate(TrackingEvent event, ShipmentContext context) {
        if (event == null) {
            throw new IllegalArgumentException("Tracking event cannot be null.");
        }
        if (context == null) {
            throw new IllegalArgumentException("Shipment context cannot be null.");
        }
        if (context.getShipment() != shipment) {
            throw new IllegalArgumentException(
                    "Shipment context does not belong to this subject."
            );
        }
        context.applyTrackingEvent(event);//bb3to llstate 3lshan yconfirm eltransation bta3o
        notifyObservers(event);
    }
    private void notifyObservers(TrackingEvent event) {
        for (TrackingObserver observer : observers) {
            observer.update(event);
        }
    }
    public int getObserverCount() {
        return observers.size();
    }
}
