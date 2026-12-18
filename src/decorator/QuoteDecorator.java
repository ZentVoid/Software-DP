package decorator;

import abstractfactory.*;
import strategy.*;
import decorator.*;
import model.CarrierId;

public abstract class QuoteDecorator implements Quote {
    protected final Quote wrapped;

    protected QuoteDecorator(Quote wrapped) {
        this.wrapped = wrapped;
    }

    @Override public CarrierId getCarrierId() { return wrapped.getCarrierId(); }
    @Override public String getSpeedTier() { return wrapped.getSpeedTier(); }
}