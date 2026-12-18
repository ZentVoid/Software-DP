package strategy;

import abstractfactory.*;
import strategy.*;
import decorator.*;
import composite.ShippableItem;

public interface PricingStrategy {
    double calculateBaseRate(ShippableItem item, double distanceKm, String speedTier);
    String getStrategyName();
}