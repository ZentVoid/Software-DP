package abstractfactory;

import abstractfactory.*;
import strategy.*;
import decorator.*;
import composite.ShippableItem;
import model.Shipment;

public interface LabelFormatter {
    String formatLabel(Shipment shipment, ShippableItem item, Quote quote);
}