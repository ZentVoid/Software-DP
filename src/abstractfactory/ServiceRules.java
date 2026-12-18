package abstractfactory;

import abstractfactory.*;
import strategy.*;
import decorator.*;
import composite.ShippableItem;
import model.Address;

public interface ServiceRules {
    double getMaxWeightKg();
    int getEstimatedDays(String speedTier);
    boolean supportsTier(String speedTier);
    void validate(ShippableItem item, Address sender, Address recipient, String speedTier);
}