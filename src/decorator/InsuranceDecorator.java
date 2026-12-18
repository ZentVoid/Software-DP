package decorator;

import abstractfactory.*;
import strategy.*;
import decorator.*;
public class InsuranceDecorator extends QuoteDecorator {
    private final double fee;

    public InsuranceDecorator(Quote wrapped, double fee) {
        super(wrapped);
        this.fee = fee;
    }

    @Override
    public double getCost() {
        return Math.round((wrapped.getCost() + fee) * 100.0) / 100.0;
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " + Insurance ($" + fee + ")";
    }
}