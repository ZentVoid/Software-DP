package adapter;

import model.TrackingEvent;

import java.util.HashMap;
import java.util.Map;

/** Adapter: converts the AeroFreight key-value feed (CarrierBFeed) into the common TrackingEvent. */
public class AeroFreightTrackingAdapter implements CarrierTrackingFeed {
    private final CarrierBFeed feed;

    public AeroFreightTrackingAdapter(CarrierBFeed feed) {
        if (feed == null) {
            throw new IllegalArgumentException("AeroFreight feed cannot be null.");
        }
        this.feed = feed;
    }

    @Override
    public TrackingEvent getTrackingEvent() {
        String data = feed.retrieveParcelInfo();
        Map<String, String> fields = new HashMap<>();
        for (String pair : data.split("\\|")) {
            String[] parts = pair.split(":", 2);
            if (parts.length != 2) {
                throw new IllegalArgumentException("Invalid AeroFreight field: " + pair);
            }
            fields.put(parts[0].trim(), parts[1].trim());
        }
        return TrackingEventParser.build(fields.get("shipment_state"), fields.get("location"),
                fields.get("description"), fields.get("exception"));
    }
}