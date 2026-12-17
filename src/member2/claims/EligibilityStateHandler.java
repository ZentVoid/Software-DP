
package member2.claims;

import shared.Shipment;
import shared.ShipmentStatus;

public class EligibilityStateHandler extends ClaimHandler {
    @Override
    protected boolean canHandle(ClaimRequest request) {
        if (request == null || request.getShipment() == null) {
            System.out.println("Eligibility validation failed: Invalid request.");
            return false;
        }
        Shipment shipment = request.getShipment();
        ShipmentStatus status = shipment.getStatus();
        ClaimType type = request.getType();
        boolean eligible = false;
        switch (type) {
            case RETURN:
                eligible = status == ShipmentStatus.DELIVERED || status == ShipmentStatus.EXCEPTION;
                break;
            case DAMAGED:
                eligible = status == ShipmentStatus.DELIVERED || status == ShipmentStatus.EXCEPTION;
                break;
            case LOST:
                eligible = status == ShipmentStatus.IN_TRANSIT || status == ShipmentStatus.EXCEPTION;
                break;
            case LATE:
                eligible = status == ShipmentStatus.IN_TRANSIT || status == ShipmentStatus.DELIVERED;
                break;
        }
        if (!eligible) {
            System.out.println("Eligibility validation failed: Claim type is not eligible for this shipment status.");
            return false;
        }
        System.out.println("Shipment eligibility validation passed.");
        return true;
    }
}
