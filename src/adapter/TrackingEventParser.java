package adapter;

import model.ShipmentStatus;
import model.TrackingEvent;

import java.time.LocalDateTime;

/** Helper used by the carrier adapters to build a validated TrackingEvent from raw text values. */
final class TrackingEventParser {
    private TrackingEventParser() {
    }

    static TrackingEvent build(String statusValue, String location, String message, String exceptionValue) {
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