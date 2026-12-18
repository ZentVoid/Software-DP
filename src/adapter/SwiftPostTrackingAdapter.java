package adapter;

import model.TrackingEvent;

import java.util.HashMap;
import java.util.Map;

/** Adapter: converts the SwiftPost CSV feed (CarrierAFeed) into the common TrackingEvent. */
public class SwiftPostTrackingAdapter implements CarrierTrackingFeed {
    private final CarrierAFeed feed;

    public SwiftPostTrackingAdapter(CarrierAFeed feed) {
        if (feed == null) {
            throw new IllegalArgumentException("SwiftPost feed cannot be null.");
        }
        this.feed = feed;
    }

    @Override
    public TrackingEvent getTrackingEvent() {
        String data = feed.fetchTrackingData();
        String[] lines = data.split("\\R");
        if (lines.length != 2) {
            throw new IllegalArgumentException("Invalid SwiftPost CSV data.");
        }
        String[] headers = lines[0].split(",", -1);
        String[] values = lines[1].split(",", -1);
        if (headers.length != 5 || values.length != 5) {
            throw new IllegalArgumentException("Invalid SwiftPost CSV columns.");
        }
        Map<String, String> fields = new HashMap<>();
        for (int i = 0; i < headers.length; i++) {
            fields.put(headers[i].trim(), values[i].trim());
        }
        return TrackingEventParser.build(fields.get("current_status"), fields.get("location"),
                fields.get("message"), fields.get("exception"));
    }
}