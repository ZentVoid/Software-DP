package member1.quoting;

import member1.packing.ShippableItem;
import shared.Address;

public interface ServiceRules {
    double getMaxWeightKg();
    int getEstimatedDays(String speedTier);
    boolean supportsTier(String speedTier);
    void validate(ShippableItem item, Address sender, Address recipient, String speedTier);
}