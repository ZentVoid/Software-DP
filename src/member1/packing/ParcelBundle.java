package member1.packing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ParcelBundle implements ShippableItem {
    private final String bundleName;
    private final List<ShippableItem> items = new ArrayList<ShippableItem>();

    public ParcelBundle(String bundleName) {
        this.bundleName = bundleName;
    }

    public void addItem(ShippableItem item) {
        items.add(item);
    }

    public void removeItem(ShippableItem item) {
        items.remove(item);
    }

    public List<ShippableItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    @Override
    public String getName() {
        return bundleName;
    }

    @Override
    public double getTotalWeightKg() {
        double sum = 0;
        for (ShippableItem item : items) {
            sum += item.getTotalWeightKg();
        }
        return sum;
    }

    @Override
    public double getTotalVolumeCm3() {
        double sum = 0;
        for (ShippableItem item : items) {
            sum += item.getTotalVolumeCm3();
        }
        return sum;
    }

    @Override
    public String getContentsSummary() {
        StringBuilder sb = new StringBuilder(bundleName + " [");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(items.get(i).getContentsSummary());
        }
        sb.append("]");
        return sb.toString();
    }

    @Override
    public String toString() {
        return String.format("BUNDLE: %s (%d items, %.2f kg)", bundleName, items.size(), getTotalWeightKg());
    }
}