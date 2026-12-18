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
import observer.CustomerNotificationObserver;
import observer.MerchantNotificationObserver;
import observer.TrackingSubject;
import model.Shipment;
import model.TrackingEvent;

public class AdapterPatternTest {
    public static void main(String[] args) {
        Shipment shipment = new Shipment("S004", "M001");
        ShipmentContext context = new ShipmentContext(shipment);

        context.reserve();
        context.pickUp();

        TrackingSubject subject = new TrackingSubject(shipment);

        subject.attach(new CustomerNotificationObserver("Reem"));
        subject.attach(new MerchantNotificationObserver("Store A"));

        System.out.println("Number of observers: " + subject.getObserverCount());

        // SwiftPost CSV Adapter
        CarrierTrackingFeed swiftPost =
                new SwiftPostTrackingAdapter(new CarrierAFeed());

        testCarrier(
                "SWIFTPOST CSV",
                swiftPost,
                context,
                subject,
                "PICKED_UP",
                "IN_TRANSIT"
        );

        // AeroFreight Key-Value Adapter
        CarrierTrackingFeed aeroFreight =
                new AeroFreightTrackingAdapter(new CarrierBFeed());

        testCarrier(
                "AEROFREIGHT KEY-VALUE",
                aeroFreight,
                context,
                subject,
                "IN_TRANSIT",
                "OUT_FOR_DELIVERY"
        );

        // EcoCourier :: Adapter
        CarrierTrackingFeed ecoCourier =
                new EcoCourierTrackingAdapter(new CarrierCFeed());

        testCarrier(
                "ECOCOURIER :: FORMAT",
                ecoCourier,
                context,
                subject,
                "OUT_FOR_DELIVERY",
                "EXCEPTION"
        );

        System.out.println("\n========== FINAL RESULTS ==========");
        System.out.println("Final Shipment Status: " + shipment.getStatus());
        System.out.println("Tracking History Size: " + shipment.getTrackingHistory().size());
        System.out.println("Observers: " + subject.getObserverCount());
    }

    private static void testCarrier(
            String carrierName,
            CarrierTrackingFeed adapter,
            ShipmentContext context,
            TrackingSubject subject,
            String requiredStatus,
            String expectedStatus
    ) {
        System.out.println("\n========== " + carrierName + " ==========");

        try {
            TrackingEvent event = adapter.getTrackingEvent();

            System.out.println("Adapted Status: " + event.getStatus());
            System.out.println("Adapted Location: " + event.getLocation());
            System.out.println("Adapted Message: " + event.getMessage());

            if (!context.getCurrentStatus().name().equals(requiredStatus)) {
                throw new IllegalStateException(
                        "Expected current status " + requiredStatus
                                + " but found " + context.getCurrentStatus()
                );
            }

            if (!event.getStatus().name().equals(expectedStatus)) {
                throw new IllegalStateException(
                        "Expected event status " + expectedStatus
                                + " but received " + event.getStatus()
                );
            }

            subject.publishValidatedUpdate(event, context);

            System.out.println("Adapter test: PASSED");
            System.out.println("Current State: " + context.getCurrentStatus());

        } catch (Exception ex) {
            System.out.println("Adapter test: FAILED");
            System.out.println("Reason: " + ex.getMessage());
            throw new IllegalStateException(
                    carrierName + " test failed.",
                    ex
            );
        }
    }
}
