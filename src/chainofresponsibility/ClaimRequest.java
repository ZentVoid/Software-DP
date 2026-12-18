package chainofresponsibility;

import command.*;
import chainofresponsibility.*;
import model.Shipment;
import java.time.LocalDateTime;
public class ClaimRequest {

    private final Shipment shipment;//elshohna elly elclients by'dem talb 3aleha
    private final ClaimType type;//type eltalab
    private final double claimAmount;//amount elta3weid elmatloba
    private final boolean evidenceProvided;//hal fe esbat
    private final LocalDateTime requestDate;//tarekh ta'dem elrequest
    public ClaimRequest(Shipment shipment, ClaimType type, double claimAmount, boolean evidenceProvided, LocalDateTime requestDate) {
        if (shipment == null) {
            throw new IllegalArgumentException("Shipment cannot be null.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Claim type cannot be null.");
        }
        if (claimAmount < 0) {
            throw new IllegalArgumentException("Claim amount cannot be negative.");
        }
        if (requestDate == null) {
            throw new IllegalArgumentException("Request date cannot be null.");
        }
        this.shipment = shipment;
        this.type = type;
        this.claimAmount = claimAmount;
        this.evidenceProvided = evidenceProvided;
        this.requestDate = requestDate;
    }
    public Shipment getShipment() {
        return shipment;
    }
    public ClaimType getType() {
        return type;
    }
    public double getClaimAmount() {
        return claimAmount;
    }
    public boolean isEvidenceProvided() {
        return evidenceProvided;
    }
    public LocalDateTime getRequestDate() {
        return requestDate;
    }
}
