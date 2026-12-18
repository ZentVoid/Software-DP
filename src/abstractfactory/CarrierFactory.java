package abstractfactory;

import abstractfactory.*;
import strategy.*;
import decorator.*;
import model.CarrierId;
import java.util.List;

public interface CarrierFactory {
    CarrierId getCarrierId();
    String getDisplayName();
    List<String> getAvailableTiers();
    PricingStrategy createPricingStrategy();
    LabelFormatter createLabelFormatter();
    ServiceRules createServiceRules();
}