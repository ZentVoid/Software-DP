package decorator;

import abstractfactory.*;
import strategy.*;
import decorator.*;
import model.CarrierId;

public class BaseQuote implements Quote {
    private final CarrierId carrierId;
    private final String speedTier;
    private final double baseCost;

    public BaseQuote(CarrierId carrierId, String speedTier, double baseCost) {
        this.carrierId = carrierId;
        this.speedTier = speedTier;
        this.baseCost = baseCost;
    }

    @Override public CarrierId getCarrierId() { return carrierId; }
    @Override public String getSpeedTier() { return speedTier; }
    @Override public double getCost() { return baseCost; }
    @Override public String getDescription() { return carrierId + " (" + speedTier + ")"; }
}