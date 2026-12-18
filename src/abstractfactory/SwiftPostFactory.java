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

public class SwiftPostFactory implements CarrierFactory {
    @Override public CarrierId getCarrierId() { return CarrierId.SWIFTPOST; }
    @Override public String getDisplayName() { return "SwiftPost National"; }
    @Override public List<String> getAvailableTiers() { return Arrays.asList("Standard", "Express", "Overnight"); }
    @Override public PricingStrategy createPricingStrategy() { return new WeightDistanceStrategy(); }

    @Override
    public LabelFormatter createLabelFormatter() {
        return new LabelFormatter() {
            @Override
            public String formatLabel(Shipment s, ShippableItem item, Quote q) {
                return "=== [SWIFTPOST LABEL] ===\n"
                     + "Tracking ID : " + s.getId() + "\n"
                     + "Service     : " + q.getDescription() + "\n"
                     + "From        : " + s.getSender() + "\n"
                     + "To          : " + s.getRecipient() + "\n"
                     + "Contents    : " + item.getContentsSummary() + "\n"
                     + "Weight      : " + String.format("%.2f kg", item.getTotalWeightKg()) + "\n"
                     + "Total Cost  : $" + String.format("%.2f", q.getCost()) + "\n"
                     + "=========================";
            }
        };
    }

    @Override
    public ServiceRules createServiceRules() {
        return new ServiceRules() {
            @Override public double getMaxWeightKg() { return 50.0; }
            @Override public int getEstimatedDays(String tier) {
                if ("Overnight".equalsIgnoreCase(tier)) return 1;
                if ("Express".equalsIgnoreCase(tier)) return 2;
                return 4;
            }
            @Override public boolean supportsTier(String tier) { return true; }
            @Override public void validate(ShippableItem item, Address sender, Address recipient, String tier) {
                if (item.getTotalWeightKg() > getMaxWeightKg()) {
                    throw new IllegalArgumentException("SwiftPost max weight is 50 kg.");
                }
            }
        };
    }
}