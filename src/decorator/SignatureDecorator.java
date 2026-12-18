package decorator;

import abstractfactory.*;
import strategy.*;
import decorator.*;
public class SignatureDecorator extends QuoteDecorator {
    public SignatureDecorator(Quote wrapped) {
        super(wrapped);
    }

    @Override
    public double getCost() {
        return Math.round((wrapped.getCost() + 4.50) * 100.0) / 100.0;
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " + Signature ($4.50)";
    }
}