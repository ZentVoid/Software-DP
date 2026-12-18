package observer;

import model.TrackingEvent;
public interface TrackingObserver {
    void update(TrackingEvent event);
}