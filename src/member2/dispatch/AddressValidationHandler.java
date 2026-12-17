package member2.dispatch;
import shared.Address;
import shared.Shipment;
public class AddressValidationHandler extends DispatchValidationHandler {
    @Override
    protected boolean canHandle(PickupRecord pickup) {
        if (pickup == null) {
            System.out.println("Validation failed: Pickup cannot be null.");
            return false;
        }
        Shipment shipment = pickup.getShipment();
        if (shipment == null) {
            System.out.println("Validation failed: Shipment cannot be null.");
            return false;
        }
        Address sender = shipment.getSender();
        Address recipient = shipment.getRecipient();
        if (!isValidAddress(sender)) {
            System.out.println("Validation failed: Sender address is incomplete.");
            return false;
        }
        if (!isValidAddress(recipient)) {
            System.out.println("Validation failed: Recipient address is incomplete.");
            return false;
        }
        System.out.println("Address validation passed.");
        return true;
    }
    private boolean isValidAddress(Address address) {
        if (address == null) {
            return false;
        }
        return isNotBlank(address.getStreet()) && isNotBlank(address.getCity()) && isNotBlank(address.getPostalCode()) && isNotBlank(address.getCountry());
    }
    private boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();//b3d ma ashel elspaces mykonsh empty
    }
}
