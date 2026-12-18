package strategy;

import abstractfactory.*;
import strategy.*;
import decorator.*;
import composite.ShippableItem;

public class VolumetricTierStrategy implements PricingStrategy {
    @Override
    public double calculateBaseRate(ShippableItem item, double distanceKm, String speedTier) {
        double volumetricWeight = item.getTotalVolumeCm3() / 5000.0;
        double billableWeight = Math.max(item.getTotalWeightKg(), volumetricWeight);
        double multiplier = "Overnight".equalsIgnoreCase(speedTier) ? 2.0 :
                            "Express".equalsIgnoreCase(speedTier) ? 1.45 : 1.05;
        double base = 8.50 + (billableWeight * 2.50) + (distanceKm * 0.03);
        return Math.round(base * multiplier * 100.0) / 100.0;
    }

    @Override
    public String getStrategyName() { return "Volumetric Tier"; }
}