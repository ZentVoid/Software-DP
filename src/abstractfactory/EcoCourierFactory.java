package abstractfactory;

import abstractfactory.*;
import strategy.*;
import decorator.*;
import composite.ShippableItem;
import model.Address;
import model.CarrierId;
import model.Shipment;

import java.util.Arrays;
import java.util.List;

public class EcoCourierFactory implements CarrierFactory {
    @Override public CarrierId getCarrierId() { return CarrierId.ECO_COURIER; }
    @Override public String getDisplayName() { return "EcoCourier Green Ground"; }
    @Override public List<String> getAvailableTiers() { return Arrays.asList("Standard", "Express"); }
    @Override public PricingStrategy createPricingStrategy() { return new EcoFlatZoneStrategy(); }

    @Override
    public LabelFormatter createLabelFormatter() {
        return new LabelFormatter() {
            @Override
            public String formatLabel(Shipment s, ShippableItem item, Quote q) {
                return "--- [ECO-COURIER GREEN LABEL] ---\n"
                     + "Parcel Ref : " + s.getId() + "\n"
                     + "Plan       : " + q.getDescription() + "\n"
                     + "Sender     : " + s.getSender() + "\n"
                     + "Recipient  : " + s.getRecipient() + "\n"
                     + "Items      : " + item.getContentsSummary() + "\n"
                     + "Weight     : " + String.format("%.2f kg", item.getTotalWeightKg()) + "\n"
                     + "Price      : $" + String.format("%.2f", q.getCost()) + "\n"
                     + "---------------------------------";
            }
        };
    }

    @Override
    public ServiceRules createServiceRules() {
        return new ServiceRules() {
            @Override public double getMaxWeightKg() { return 25.0; }
            @Override public int getEstimatedDays(String tier) {
                return "Express".equalsIgnoreCase(tier) ? 3 : 6;
            }
            @Override public boolean supportsTier(String tier) {
                return !"Overnight".equalsIgnoreCase(tier);
            }
            @Override public void validate(ShippableItem item, Address sender, Address recipient, String tier) {
                if (!supportsTier(tier)) {
                    throw new IllegalArgumentException("EcoCourier does not support Overnight delivery.");
                }
                if (item.getTotalWeightKg() > getMaxWeightKg()) {
                    throw new IllegalArgumentException("EcoCourier max weight is 25 kg.");
                }
            }
        };
    }
}