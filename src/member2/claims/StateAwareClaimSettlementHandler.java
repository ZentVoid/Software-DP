package member2.claims;
import member2.lifecycle.ShipmentContext;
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
            System.out.println("Settlement failed: Invalid claim request.");
            return false;
        }
        if (request.getShipment() != context.getShipment()) {
            System.out.println("Settlement failed: Shipment context mismatch.");
            return false;
        }
        if (request.getType() == ClaimType.RETURN) {
            try {
                context.returnShipment();
                System.out.println("Return approved through State Pattern. " + "Shipment status changed to RETURNED.");
                return true;
            } catch (IllegalStateException ex) {
                System.out.println("Return settlement failed: " + ex.getMessage());
                return false;
            }
        }
        return super.canHandle(request);
    }
}