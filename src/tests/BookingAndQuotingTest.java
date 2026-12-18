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
import proxy.AccountContext;
import builder.ShipmentBuilder;
import composite.Parcel;
import composite.ParcelBundle;
import abstractfactory.*;
import strategy.*;
import decorator.*;
import model.*;
import repository.*;
import proxy.IPermissionChecker;

public class BookingAndQuotingTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        AccountContext ctx = new AccountContext(new InMemoryShipmentRepository());
        User merchant = ctx.getUsers().get(0);
        User customer = ctx.getUsers().get(2);
        Address sender = ctx.getAddresses().get(0);
        Address recipient = ctx.getAddresses().get(1);

        // 1. Composite
        Parcel p1 = new Parcel("Box A", "Books", 2.0, 20, 20, 10);
        Parcel p2 = new Parcel("Box B", "Monitor", 3.5, 50, 40, 20);
        ParcelBundle bundle = new ParcelBundle("Order #1");
        bundle.addItem(p1);
        bundle.addItem(p2);
        check("Composite sums weight correctly", Math.abs(bundle.getTotalWeightKg() - 5.5) < 0.001);
        check("Composite sums volume correctly", Math.abs(bundle.getTotalVolumeCm3() - 44000.0) < 0.001);

        // 2. Abstract Factory + Strategy
        CarrierFactory swift = new SwiftPostFactory();
        CarrierFactory aero = new AeroFreightFactory();
        double swiftRate = swift.createPricingStrategy().calculateBaseRate(bundle, 200, "Express");
        double aeroRate = aero.createPricingStrategy().calculateBaseRate(bundle, 200, "Express");
        check("Abstract Factory + Strategy produce positive distinct rates", swiftRate > 0 && aeroRate > 0 && swiftRate != aeroRate);

        // 3. Decorator
        Quote base = new BaseQuote(CarrierId.SWIFTPOST, "Express", swiftRate);
        Quote decorated = new FragileHandlingDecorator(new SignatureDecorator(new InsuranceDecorator(base, 8.0)));
        check("Decorator adds all optional fees", Math.abs(decorated.getCost() - (swiftRate + 18.50)) < 0.01);
        check("Decorator builds full description", decorated.getDescription().contains("Insurance") && decorated.getDescription().contains("Fragile"));

        // 4. Proxy (deny Customer, allow Merchant)
        boolean denied = false;
        try {
            ctx.getBookingService().bookShipment(customer, sender, recipient, bundle, swift, decorated);
        } catch (SecurityException ex) {
            denied = true;
        }
        check("Proxy blocks CUSTOMER from booking shipment", denied);

        Shipment booked = ctx.getBookingService().bookShipment(merchant, sender, recipient, bundle, swift, decorated);
        check("Proxy + Builder reserves shipment for MERCHANT", booked != null && booked.getStatus() == ShipmentStatus.RESERVED);
        check("Builder generates carrier label", booked.getLabelText() != null && booked.getLabelText().contains("SWIFTPOST"));

        // 5. Builder validation
        boolean sameAddrRejected = false;
        try {
            new ShipmentBuilder()
                    .withMerchant(merchant)
                    .fromSender(sender)
                    .toRecipient(sender)
                    .withItems(bundle)
                    .usingCarrier(swift, decorated)
                    .buildAndReserve();
        } catch (IllegalStateException ex) {
            sameAddrRejected = true;
        }
        check("Builder rejects identical sender and recipient", sameAddrRejected);

        System.out.println("\n===== MEMBER 1 TEST SUMMARY =====");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("=================================");
    }

    private static void check(String name, boolean cond) {
        if (cond) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }
}