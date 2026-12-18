package chainofresponsibility;

import command.*;
import chainofresponsibility.*;
import model.Address;
import model.Shipment;

public class AddressValidationHandler extends DispatchValidationHandler {
    @Override
    protected boolean canHandle(PickupRecord pickup) {
        if (pickup == null) {
            return fail("Validation failed: Pickup cannot be null.");
        }
        Shipment shipment = pickup.getShipment();
        if (shipment == null) {
            return fail("Validation failed: Shipment cannot be null.");
        }
        if (!isValidAddress(shipment.getSender())) {
            return fail("Validation failed: Sender address is incomplete.");
        }
        if (!isValidAddress(shipment.getRecipient())) {
            return fail("Validation failed: Recipient address is incomplete.");
        }
        System.out.println("Address validation passed.");
        return true;
    }

    private boolean isValidAddress(Address address) {
        if (address == null) return false;
        return isNotBlank(address.getStreet())
                && isNotBlank(address.getCity())
                && isNotBlank(address.getPostalCode())
                && isNotBlank(address.getCountry());
    }

    private boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }
}