package member2.observer;
import shared.TrackingEvent;
public interface TrackingObserver {
    void update(TrackingEvent event);
}