package member1.packing;

public interface ShippableItem {
    String getName();
    double getTotalWeightKg();
    double getTotalVolumeCm3();
    String getContentsSummary();
}