package member1.packing;

public class Parcel implements ShippableItem {
    private final String name;
    private final String contents;
    private final double weightKg;
    private final double lengthCm;
    private final double widthCm;
    private final double heightCm;

    public Parcel(String name, String contents, double weightKg, double lengthCm, double widthCm, double heightCm) {
        this.name = name;
        this.contents = contents;
        this.weightKg = weightKg;
        this.lengthCm = lengthCm;
        this.widthCm = widthCm;
        this.heightCm = heightCm;
    }

    @Override public String getName() { return name; }
    @Override public double getTotalWeightKg() { return weightKg; }
    @Override public double getTotalVolumeCm3() { return lengthCm * widthCm * heightCm; }
    @Override public String getContentsSummary() { return name + " (" + contents + ")"; }

    @Override
    public String toString() {
        return String.format("%s [%.2f kg, %.0f cm3] - %s", name, weightKg, getTotalVolumeCm3(), contents);
    }
}