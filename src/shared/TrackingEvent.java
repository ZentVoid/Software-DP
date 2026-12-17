package shared;

import java.time.LocalDateTime;

public class TrackingEvent {
    private final LocalDateTime timestamp;
    private final ShipmentStatus status;
    private final String location;
    private final String message;
    private final boolean exception;

    public TrackingEvent(LocalDateTime timestamp, ShipmentStatus status, String location, String message, boolean exception) {
        this.timestamp = timestamp;
        this.status = status;
        this.location = location;
        this.message = message;
        this.exception = exception;
    }

    public LocalDateTime getTimestamp() { return timestamp; }
    public ShipmentStatus getStatus() { return status; }
    public String getLocation() { return location; }
    public String getMessage() { return message; }
    public boolean isException() { return exception; }

    @Override
    public String toString() {
        return "[" + timestamp + "] " + status + " @ " + location + " - " + message;
    }
}