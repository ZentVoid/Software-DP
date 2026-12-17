package member2.observer;
import shared.TrackingEvent;
public class MerchantNotificationObserver implements TrackingObserver {
    private final String merchantName;
    public MerchantNotificationObserver(String merchantName) {
        this.merchantName = merchantName;
    }
    @Override
    public void update(TrackingEvent event) {

        System.out.println("[MERCHANT NOTIFICATION] Hello "+merchantName+", shipment status updated to "+event.getStatus()+". Location: "+event.getLocation());
    }
}