package chainofresponsibility;

import command.*;
import chainofresponsibility.*;
import model.Shipment;

public class CapacityValidationHandler extends DispatchValidationHandler {
    private final double vanCapacityKg;

    public CapacityValidationHandler(double vanCapacityKg) {
        if (vanCapacityKg <= 0) {
            throw new IllegalArgumentException("Van capacity must be greater than zero.");
        }
        this.vanCapacityKg = vanCapacityKg;
    }

    @Override
    protected boolean canHandle(PickupRecord pickup) {
        if (pickup == null || pickup.getShipment() == null) {
            return fail("Capacity validation failed: Invalid pickup.");
        }
        Shipment shipment = pickup.getShipment();
        double shipmentWeight = shipment.getTotalWeightKg();
        if (shipmentWeight <= 0) {
            return fail("Capacity validation failed: Invalid shipment weight.");
        }
        if (shipmentWeight > vanCapacityKg) {
            return fail(String.format("Capacity validation failed: Shipment (%.2f kg) exceeds van capacity (%.2f kg).",
                    shipmentWeight, vanCapacityKg));
        }
        System.out.println("Capacity validation passed.");
        return true;
    }
}