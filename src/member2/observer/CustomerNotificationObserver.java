package member2.observer;
import shared.TrackingEvent;
public class CustomerNotificationObserver implements TrackingObserver {
    private final String customerName;
    public CustomerNotificationObserver(String customerName) {
        this.customerName = customerName;
    }
    @Override
    public void update(TrackingEvent event) {
        System.out.println("[CUSTOMER NOTIFICATION] Hello "+ customerName+", your shipment status is now " +event.getStatus() +" at " +event.getLocation() +". " +event.getMessage());
    }
}