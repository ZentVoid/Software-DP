package chainofresponsibility;

import command.*;
import chainofresponsibility.*;
public class EvidenceCheckHandler extends ClaimHandler {
    private static final double EVIDENCE_THRESHOLD = 25.0;

    @Override
    protected boolean canHandle(ClaimRequest request) {
        if (request == null) {
            return fail("Evidence validation failed: Request cannot be null.");
        }
        double amount = request.getClaimAmount();
        if (amount > EVIDENCE_THRESHOLD && !request.isEvidenceProvided()) {
            return fail("Evidence validation failed: Evidence is required for claims above $25.00.");
        }
        System.out.println("Evidence validation passed.");
        return true;
    }
}