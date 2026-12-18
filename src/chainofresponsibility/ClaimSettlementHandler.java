package chainofresponsibility;

import command.*;
import chainofresponsibility.*;
import model.Shipment;
import model.ShipmentStatus;
public class ClaimSettlementHandler extends ClaimHandler {
    @Override
    protected boolean canHandle(ClaimRequest request) {
        if (request == null || request.getShipment() == null) {
            System.out.println("Settlement failed: Invalid claim request.");
            return false;
        }
        Shipment shipment = request.getShipment();
        if (request.getType() == ClaimType.RETURN) {
            shipment.setStatus(ShipmentStatus.RETURNED);
            System.out.println("Return approved. Shipment status changed to RETURNED.");
        } else {
            System.out.println("Claim approved. Requested amount: $" + request.getClaimAmount());
        }

        return true;
    }
}