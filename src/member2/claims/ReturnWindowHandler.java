package member2.claims;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
public class ReturnWindowHandler extends ClaimHandler {
    private static final long RETURN_WINDOW_DAYS = 30;
    @Override
    protected boolean canHandle(ClaimRequest request) {
        if (request == null) {
            System.out.println("Validation failed: Claim request cannot be null.");
            return false;
        }
        LocalDateTime shipmentDate = request.getShipment().getCreatedAt();//eldate elly elshohna et3amlt feh
        LocalDateTime requestDate = request.getRequestDate();//elldate elly elrequest at3ml feh
        long daysBetween = ChronoUnit.DAYS.between(shipmentDate, requestDate);//bageb eldiff blDAYS
        if (daysBetween < 0 || daysBetween > RETURN_WINDOW_DAYS) {
            System.out.println("Validation failed: Request is outside the 30-day return window.");
            return false;
        }
        System.out.println("Return window validation passed.");
        return true;
    }
}