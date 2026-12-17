package member1.quoting;

import shared.CarrierId;
import java.util.List;

public interface CarrierFactory {
    CarrierId getCarrierId();
    String getDisplayName();
    List<String> getAvailableTiers();
    PricingStrategy createPricingStrategy();
    LabelFormatter createLabelFormatter();
    ServiceRules createServiceRules();
}