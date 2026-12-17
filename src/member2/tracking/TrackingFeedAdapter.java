package member2.tracking;
import shared.TrackingEvent;
import shared.ShipmentStatus;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
public class TrackingFeedAdapter implements CarrierTrackingFeed {
    private final CarrierAFeed carrierA;
    private final CarrierBFeed carrierB;
    private final CarrierCFeed carrierC;
    public TrackingFeedAdapter(CarrierAFeed carrierA) {
        if (carrierA == null) {
            throw new IllegalArgumentException("Carrier A feed cannot be null.");
        }
        this.carrierA = carrierA;
        this.carrierB = null;
        this.carrierC = null;
    }
    public TrackingFeedAdapter(CarrierBFeed carrierB) {
        if (carrierB == null) {
            throw new IllegalArgumentException("Carrier B feed cannot be null.");
        }
        this.carrierA = null;
        this.carrierB = carrierB;
        this.carrierC = null;
    }

    public TrackingFeedAdapter(CarrierCFeed carrierC) {
        if (carrierC == null) {
            throw new IllegalArgumentException("Carrier C feed cannot be null.");
        }
        this.carrierA = null;
        this.carrierB = null;
        this.carrierC = carrierC;
    }
    @Override
    public TrackingEvent getTrackingEvent() {
        if (carrierA != null) {
            return adaptCarrierA(carrierA.fetchTrackingData());
        }
        if (carrierB != null) {
            return adaptCarrierB(carrierB.retrieveParcelInfo());
        }
        if (carrierC != null) {
            return adaptCarrierC(carrierC.retrieveTrackingInfo());
        }
        throw new IllegalStateException("No carrier feed available.");
    }
    // b7awel data bta3 SwiftPost mn CSV le TrackingEvent
    private TrackingEvent adaptCarrierA(String data) {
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
        return createEvent(fields.get("current_status"), fields.get("location"), fields.get("message"), fields.get("exception"));
    }
    // b7awel data bta3 AeroFreight mn Key-Value le TrackingEvent
    private TrackingEvent adaptCarrierB(String data) {
        Map<String, String> fields = new HashMap<>();
        String[] pairs = data.split("\\|");
        for (String pair : pairs) {
            String[] parts = pair.split(":", 2);
            if (parts.length != 2) {
                throw new IllegalArgumentException(
                        "Invalid AeroFreight field: " + pair
                );
            }
            fields.put(parts[0].trim(), parts[1].trim());
        }
        return createEvent(fields.get("shipment_state"), fields.get("location"), fields.get("description"), fields.get("exception"));
    }

    // b7awel data bta3 EcoCourier mn :: format le TrackingEvent
    private TrackingEvent adaptCarrierC(String data) {
        String[] fields = data.split("::", -1);
        if (fields.length != 5) {
            throw new IllegalArgumentException(
                    "Invalid EcoCourier tracking data."
            );
        }
        return createEvent(fields[1], fields[2], fields[3], fields[4]);
    }

    // b3mel TrackingEvent wa7ed mn el formats el talata
    private TrackingEvent createEvent(String statusValue, String location, String message, String exceptionValue) {
        if (statusValue == null || location == null || message == null || exceptionValue == null) {
            throw new IllegalArgumentException("Carrier tracking data is missing required fields.");
        }
        ShipmentStatus status;
        try {
            status = ShipmentStatus.valueOf(statusValue.trim());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unsupported shipment status: " + statusValue);
        }
        boolean exception;
        if ("true".equalsIgnoreCase(exceptionValue.trim())) {
            exception = true;
        } else if ("false".equalsIgnoreCase(exceptionValue.trim())) {
            exception = false;
        } else {
            throw new IllegalArgumentException("Invalid exception value: " + exceptionValue);
        }
        return new TrackingEvent(LocalDateTime.now(), status, location.trim(), message.trim(), exception);
    }
}
