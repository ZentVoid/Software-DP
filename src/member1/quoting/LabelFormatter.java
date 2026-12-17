package member1.quoting;

import member1.packing.ShippableItem;
import shared.Shipment;

public interface LabelFormatter {
    String formatLabel(Shipment shipment, ShippableItem item, Quote quote);
}