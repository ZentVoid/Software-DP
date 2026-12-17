package member1.quoting;

import shared.CarrierId;

public abstract class QuoteDecorator implements Quote {
    protected final Quote wrapped;

    protected QuoteDecorator(Quote wrapped) {
        this.wrapped = wrapped;
    }

    @Override public CarrierId getCarrierId() { return wrapped.getCarrierId(); }
    @Override public String getSpeedTier() { return wrapped.getSpeedTier(); }
}