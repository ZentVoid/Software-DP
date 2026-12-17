package member2.claims;
public class EvidenceCheckHandler extends ClaimHandler {
    private static final double EVIDENCE_THRESHOLD = 25.0;
    @Override
    protected boolean canHandle(ClaimRequest request) {
        if (request == null) {
            System.out.println("Evidence validation failed: Request cannot be null.");
            return false;
        }
        double amount = request.getClaimAmount();
        if (amount > EVIDENCE_THRESHOLD && !request.isEvidenceProvided()) {
            System.out.println("Evidence validation failed: Evidence is required for claims above $25.");
            return false;
        }
        System.out.println("Evidence validation passed.");
        return true;
    }
}