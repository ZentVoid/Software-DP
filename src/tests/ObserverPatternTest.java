package tests;

import abstractfactory.*;
import adapter.*;
import builder.*;
import chainofresponsibility.*;
import command.*;
import composite.*;
import decorator.*;
import model.*;
import observer.*;
import proxy.*;
import reports.*;
import repository.*;
import state.*;
import strategy.*;
import ui.*;
import state.ShipmentContext;
import model.Shipment;
import model.TrackingEvent;
import model.ShipmentStatus;
import java.time.LocalDateTime;
public class ObserverPatternTest {
    public static void main(String[] args) {
        // Create a shipment
        Shipment shipment = new Shipment("S003", "M001");
        // Create State Context
        ShipmentContext context = new ShipmentContext(shipment);
        // Prepare shipment for tracking updates
        context.reserve();
        context.pickUp();
        // Create Subject
        TrackingSubject subject = new TrackingSubject(shipment);
        // Create Observers
        CustomerNotificationObserver customer = new CustomerNotificationObserver("Reem");
        MerchantNotificationObserver merchant = new MerchantNotificationObserver("Store A");
        CountingObserver counter = new CountingObserver();
        // Subscribe observers
        subject.attach(customer);
        subject.attach(merchant);
        subject.attach(counter);
        System.out.println("Number of observers: " + subject.getObserverCount());
        // First update: IN_TRANSIT (Valid)
        TrackingEvent event1 = new TrackingEvent(LocalDateTime.now(), ShipmentStatus.IN_TRANSIT, "Cairo", "Shipment is in transit.", false);
        System.out.println("\n--- Valid Update: IN_TRANSIT ---");
        subject.publishValidatedUpdate(event1, context);
        System.out.println("Current State: " + context.getCurrentStatus());
        System.out.println("Notifications received: " + counter.getCount());
        // Second update: DELIVERED (Invalid from IN_TRANSIT)
        TrackingEvent event2 = new TrackingEvent(LocalDateTime.now(), ShipmentStatus.DELIVERED, "Giza", "Shipment delivered successfully.", false);
        System.out.println("\n--- Invalid Update: DELIVERED ---");
        int historyBefore = shipment.getTrackingHistory().size();
        int notificationsBefore = counter.getCount();
        try {
            subject.publishValidatedUpdate(event2, context);
        } catch (IllegalStateException exception) {
            System.out.println("Transition rejected: " + exception.getMessage());
        }
        System.out.println("Current State: " + context.getCurrentStatus());
        System.out.println("Notifications received: " + counter.getCount());
        System.out.println("Tracking history unchanged: " + (historyBefore == shipment.getTrackingHistory().size()));
        System.out.println("No new notifications: " + (notificationsBefore == counter.getCount()));
        // Third update: OUT_FOR_DELIVERY (Valid)
        TrackingEvent event3 = new TrackingEvent(LocalDateTime.now(), ShipmentStatus.OUT_FOR_DELIVERY, "Giza", "Shipment is out for delivery.", false);
        System.out.println("\n--- Valid Update: OUT_FOR_DELIVERY ---");
        subject.publishValidatedUpdate(event3, context);
        System.out.println("Current State: " + context.getCurrentStatus());
        System.out.println("Notifications received: " + counter.getCount());
        // Fourth update: DELIVERED (Valid)
        TrackingEvent event4 = new TrackingEvent(LocalDateTime.now(), ShipmentStatus.DELIVERED, "Giza", "Shipment delivered successfully.", false);
        System.out.println("\n--- Valid Update: DELIVERED ---");
        subject.publishValidatedUpdate(event4, context);
        System.out.println("Current State: " + context.getCurrentStatus());
        System.out.println("Notifications received: " + counter.getCount());
        System.out.println("\n--- Final Results ---");
        System.out.println("Remaining observers: " + subject.getObserverCount());
        System.out.println("Tracking history size: " + shipment.getTrackingHistory().size());
    }
    //b3d kol notification byzawed elcounter 3lshan net2aked en elobservers etb3tlhom notifications
    private static class CountingObserver implements TrackingObserver {
        private int count = 0;
        @Override
        public void update(TrackingEvent event) {
            count++;
        }
        public int getCount() {
            return count;
        }
    }
}
