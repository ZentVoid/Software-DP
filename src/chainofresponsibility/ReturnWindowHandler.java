package chainofresponsibility;

import command.*;
import chainofresponsibility.*;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class ReturnWindowHandler extends ClaimHandler {
    private static final long RETURN_WINDOW_DAYS = 30;

    @Override
    protected boolean canHandle(ClaimRequest request) {
        if (request == null) {
            return fail("Validation failed: Claim request cannot be null.");
        }
        LocalDateTime shipmentDate = request.getShipment().getCreatedAt();
        LocalDateTime requestDate = request.getRequestDate();
        long daysBetween = ChronoUnit.DAYS.between(shipmentDate, requestDate);
        if (daysBetween < 0 || daysBetween > RETURN_WINDOW_DAYS) {
            return fail("Validation failed: Request is outside the 30-day return window (" + daysBetween + " days).");
        }
        System.out.println("Return window validation passed.");
        return true;
    }
}