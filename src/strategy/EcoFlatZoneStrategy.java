package strategy;

import abstractfactory.*;
import strategy.*;
import decorator.*;
import composite.ShippableItem;

public class EcoFlatZoneStrategy implements PricingStrategy {
    @Override
    public double calculateBaseRate(ShippableItem item, double distanceKm, String speedTier) {
        double zoneFee = distanceKm <= 100 ? 5.0 : (distanceKm <= 500 ? 11.0 : 18.0);
        double speedFee = "Express".equalsIgnoreCase(speedTier) ? 6.0 : 0.0;
        double base = zoneFee + (item.getTotalWeightKg() * 1.40) + speedFee;
        return Math.round(base * 100.0) / 100.0;
    }

    @Override
    public String getStrategyName() { return "Eco Flat Zone"; }
}