package chainofresponsibility;

import command.*;
import chainofresponsibility.*;
import state.ShipmentContext;

public class StateAwareClaimSettlementHandler extends ClaimSettlementHandler {
    private final ShipmentContext context;

    public StateAwareClaimSettlementHandler(ShipmentContext context) {
        if (context == null) {
            throw new IllegalArgumentException("Shipment context cannot be null.");
        }
        this.context = context;
    }

    @Override
    protected boolean canHandle(ClaimRequest request) {
        if (request == null || request.getShipment() == null) {
            return fail("Settlement failed: Invalid claim request.");
        }
        if (request.getShipment() != context.getShipment()) {
            return fail("Settlement failed: Shipment context mismatch.");
        }
        if (request.getType() == ClaimType.RETURN) {
            try {
                context.returnShipment();
                System.out.println("Return approved through State Pattern. Shipment status changed to RETURNED.");
                return true;
            } catch (IllegalStateException ex) {
                return fail("Return settlement failed: " + ex.getMessage());
            }
        }
        return super.canHandle(request);
    }
}