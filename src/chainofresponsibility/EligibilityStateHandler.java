package chainofresponsibility;

import command.*;
import chainofresponsibility.*;
import model.Shipment;
import model.ShipmentStatus;

public class EligibilityStateHandler extends ClaimHandler {
    @Override
    protected boolean canHandle(ClaimRequest request) {
        if (request == null || request.getShipment() == null) {
            return fail("Eligibility validation failed: Invalid request.");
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
            return fail("Eligibility validation failed: " + type + " claim is not allowed when shipment status is " + status + ".");
        }
        System.out.println("Shipment eligibility validation passed.");
        return true;
    }
}