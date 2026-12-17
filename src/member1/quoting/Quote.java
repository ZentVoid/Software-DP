package member1.quoting;

import shared.CarrierId;

public interface Quote {
    CarrierId getCarrierId();
    String getSpeedTier();
    double getCost();
    String getDescription();
}