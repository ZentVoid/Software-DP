package member2.tracking;
import shared.TrackingEvent;
import shared.ShipmentStatus;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
public class TrackingFileFeed implements CarrierTrackingFeed {
    private final Path filePath;
    public TrackingFileFeed(Path filePath) {
        if(filePath == null || !Files.isRegularFile(filePath)) {
            throw new IllegalArgumentException("Please select a valid tracking file.");
        }
        String fileName = filePath.getFileName().toString().toLowerCase();
        if(!fileName.endsWith(".txt") && !fileName.endsWith(".csv")) {
            throw new IllegalArgumentException("Only TXT and CSV files are supported.");
        }
        this.filePath = filePath;
    }
    @Override
    public TrackingEvent getTrackingEvent() {
        try {
            String data = Files.readString(filePath).trim();
            if(data.isEmpty()) {
                throw new IllegalArgumentException("Tracking file is empty.");
            }
            if(data.contains("current_status") && data.contains(",")) {
                return parseCsv(data);
            }
            if(data.contains("shipment_state:") && data.contains("|")) {
                return parseKeyValue(data);
            }
            if(data.contains("::")) {
                return parseEcoCourier(data);
            }
            throw new IllegalArgumentException("Unknown tracking file format.");
        } catch(IOException ex) {
            throw new IllegalArgumentException("Could not read tracking file: " + ex.getMessage());
        }
    }
    // b7awel CSV data le TrackingEvent
    private TrackingEvent parseCsv(String data) {
        String[] lines = data.split("\\R");
        if(lines.length != 2) {
            throw new IllegalArgumentException("CSV file must contain a header and one data row.");
        }
        String[] headers = lines[0].split(",",-1);
        String[] values = lines[1].split(",",-1);
        if(headers.length != 5 || values.length != 5) {
            throw new IllegalArgumentException("CSV file must contain exactly 5 columns.");
        }
        Map<String,String> fields = new HashMap<>();
        for(int i=0;i<headers.length;i++) {
            fields.put(headers[i].trim(),values[i].trim());
        }
        return createEvent(fields.get("current_status"),fields.get("location"),fields.get("message"),fields.get("exception"));
    }
    // b7awel Key-Value data le TrackingEvent
    private TrackingEvent parseKeyValue(String data) {
        Map<String,String> fields = new HashMap<>();
        String[] pairs = data.split("\\|");
        for(String pair : pairs) {
            String[] parts = pair.split(":",2);
            if(parts.length != 2) {
                throw new IllegalArgumentException("Invalid Key-Value field: " + pair);
            }
            fields.put(parts[0].trim(),parts[1].trim());
        }
        return createEvent(fields.get("shipment_state"),fields.get("location"),fields.get("description"),fields.get("exception"));
    }
    // b7awel EcoCourier :: data le TrackingEvent
    private TrackingEvent parseEcoCourier(String data) {
        String[] fields = data.split("::",-1);
        if(fields.length != 5) {
            throw new IllegalArgumentException("Invalid EcoCourier tracking data.");
        }
        return createEvent(fields[1],fields[2],fields[3],fields[4]);
    }
    // b3mel TrackingEvent mo7ad mn el data
    private TrackingEvent createEvent(String statusValue,String location,String message,String exceptionValue) {
        if(statusValue == null || location == null || message == null || exceptionValue == null || statusValue.isBlank() || location.isBlank() || message.isBlank()) {
            throw new IllegalArgumentException("Tracking file is missing required fields.");
        }
        ShipmentStatus status;
        try {
            status = ShipmentStatus.valueOf(statusValue.trim());
        } catch(IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unsupported shipment status: " + statusValue);
        }
        boolean exception;
        if("true".equalsIgnoreCase(exceptionValue.trim())) {
            exception = true;
        } else if("false".equalsIgnoreCase(exceptionValue.trim())) {
            exception = false;
        } else {
            throw new IllegalArgumentException("Invalid exception value: " + exceptionValue);
        }
        return new TrackingEvent(LocalDateTime.now(),status,location.trim(),message.trim(),exception);
    }
}
