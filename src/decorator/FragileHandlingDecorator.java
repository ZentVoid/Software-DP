package decorator;

import abstractfactory.*;
import strategy.*;
import decorator.*;
public class FragileHandlingDecorator extends QuoteDecorator {
    public FragileHandlingDecorator(Quote wrapped) {
        super(wrapped);
    }

    @Override
    public double getCost() {
        return Math.round((wrapped.getCost() + 6.00) * 100.0) / 100.0;
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " + Fragile Handling ($6.00)";
    }
}