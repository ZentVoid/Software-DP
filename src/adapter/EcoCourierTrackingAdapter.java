package adapter;

import model.TrackingEvent;

/** Adapter: converts the EcoCourier "::" separated feed (CarrierCFeed) into the common TrackingEvent. */
public class EcoCourierTrackingAdapter implements CarrierTrackingFeed {
    private final CarrierCFeed feed;

    public EcoCourierTrackingAdapter(CarrierCFeed feed) {
        if (feed == null) {
            throw new IllegalArgumentException("EcoCourier feed cannot be null.");
        }
        this.feed = feed;
    }

    @Override
    public TrackingEvent getTrackingEvent() {
        String[] fields = feed.retrieveTrackingInfo().split("::", -1);
        if (fields.length != 5) {
            throw new IllegalArgumentException("Invalid EcoCourier tracking data.");
        }
        return TrackingEventParser.build(fields[1], fields[2], fields[3], fields[4]);
    }
}