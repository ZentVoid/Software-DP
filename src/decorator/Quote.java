package decorator;

import abstractfactory.*;
import strategy.*;
import decorator.*;
import model.CarrierId;

public interface Quote {
    CarrierId getCarrierId();
    String getSpeedTier();
    double getCost();
    String getDescription();
}