package strategy;

import abstractfactory.*;
import strategy.*;
import decorator.*;
import composite.ShippableItem;

public class WeightDistanceStrategy implements PricingStrategy {
    @Override
    public double calculateBaseRate(ShippableItem item, double distanceKm, String speedTier) {
        double multiplier = "Overnight".equalsIgnoreCase(speedTier) ? 1.8 :
                            "Express".equalsIgnoreCase(speedTier) ? 1.35 : 1.0;
        double base = 6.00 + (item.getTotalWeightKg() * 2.10) + (distanceKm * 0.04);
        return Math.round(base * multiplier * 100.0) / 100.0;
    }

    @Override
    public String getStrategyName() { return "Weight + Distance"; }
}