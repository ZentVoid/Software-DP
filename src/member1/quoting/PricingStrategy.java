package member1.quoting;

import member1.packing.ShippableItem;

public interface PricingStrategy {
    double calculateBaseRate(ShippableItem item, double distanceKm, String speedTier);
    String getStrategyName();
}