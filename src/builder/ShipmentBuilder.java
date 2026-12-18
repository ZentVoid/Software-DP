package builder;

import composite.ShippableItem;
import abstractfactory.CarrierFactory;
import decorator.Quote;
import model.*;
import repository.*;
import proxy.IPermissionChecker;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

public class ShipmentBuilder {
    private static final AtomicInteger SEQ = new AtomicInteger(1000);

    private User merchant;
    private Address sender;
    private Address recipient;
    private ShippableItem item;
    private CarrierFactory carrierFactory;
    private Quote quote;

    public ShipmentBuilder withMerchant(User merchant) { this.merchant = merchant; return this; }
    public ShipmentBuilder fromSender(Address sender) { this.sender = sender; return this; }
    public ShipmentBuilder toRecipient(Address recipient) { this.recipient = recipient; return this; }
    public ShipmentBuilder withItems(ShippableItem item) { this.item = item; return this; }
    public ShipmentBuilder usingCarrier(CarrierFactory factory, Quote quote) {
        this.carrierFactory = factory;
        this.quote = quote;
        return this;
    }

    public Shipment buildAndReserve() {
        if (merchant == null) throw new IllegalStateException("Merchant user is required.");
        if (sender == null || recipient == null) throw new IllegalStateException("Sender and recipient addresses are required.");
        if (sender.getId().equals(recipient.getId())) throw new IllegalStateException("Sender and recipient cannot be identical.");
        if (item == null || item.getTotalWeightKg() <= 0) throw new IllegalStateException("Valid parcel/bundle is required.");
        if (carrierFactory == null || quote == null) throw new IllegalStateException("Carrier and quote are required.");

        carrierFactory.createServiceRules().validate(item, sender, recipient, quote.getSpeedTier());

        String id = "SHP-" + SEQ.incrementAndGet();
        Shipment shipment = new Shipment(id, merchant.getId());
        shipment.setSender(sender);
        shipment.setRecipient(recipient);
        shipment.setCarrierId(carrierFactory.getCarrierId());
        shipment.setServiceTier(quote.getSpeedTier());
        shipment.setTotalWeightKg(item.getTotalWeightKg());
        shipment.setTotalCost(quote.getCost());

        String label = carrierFactory.createLabelFormatter().formatLabel(shipment, item, quote);
        shipment.setLabelText(label);
        shipment.addTrackingEvent(new TrackingEvent(
                LocalDateTime.now(),
                ShipmentStatus.RESERVED,
                sender.getCity(),
                "Shipment reserved with " + carrierFactory.getDisplayName() + " (" + quote.getDescription() + ")",
                false
        ));
        return shipment;
    }
}