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

public class AeroFreightFactory implements CarrierFactory {
    @Override public CarrierId getCarrierId() { return CarrierId.AERO_FREIGHT; }
    @Override public String getDisplayName() { return "AeroFreight Air Cargo"; }
    @Override public List<String> getAvailableTiers() { return Arrays.asList("Standard", "Express", "Overnight"); }
    @Override public PricingStrategy createPricingStrategy() { return new VolumetricTierStrategy(); }

    @Override
    public LabelFormatter createLabelFormatter() {
        return new LabelFormatter() {
            @Override
            public String formatLabel(Shipment s, ShippableItem item, Quote q) {
                return ">>> AERO-FREIGHT AIR WAYBILL <<<\n"
                     + "AWB#    : " + s.getId() + "\n"
                     + "PLAN    : " + q.getDescription() + "\n"
                     + "ORIGIN  : " + s.getSender().getCity() + " (" + s.getSender().getPostalCode() + ")\n"
                     + "DEST    : " + s.getRecipient().getCity() + " (" + s.getRecipient().getPostalCode() + ")\n"
                     + "CARGO   : " + item.getContentsSummary() + "\n"
                     + "MASS/VOL: " + String.format("%.2f kg / %.0f cm3", item.getTotalWeightKg(), item.getTotalVolumeCm3()) + "\n"
                     + "CHARGE  : $" + String.format("%.2f", q.getCost()) + "\n"
                     + ">>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>";
            }
        };
    }

    @Override
    public ServiceRules createServiceRules() {
        return new ServiceRules() {
            @Override public double getMaxWeightKg() { return 120.0; }
            @Override public int getEstimatedDays(String tier) {
                if ("Overnight".equalsIgnoreCase(tier)) return 1;
                if ("Express".equalsIgnoreCase(tier)) return 2;
                return 3;
            }
            @Override public boolean supportsTier(String tier) { return true; }
            @Override public void validate(ShippableItem item, Address sender, Address recipient, String tier) {
                if (item.getTotalWeightKg() > getMaxWeightKg()) {
                    throw new IllegalArgumentException("AeroFreight max weight is 120 kg.");
                }
            }
        };
    }
}