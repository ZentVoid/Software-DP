package member1.accounts;

import member1.booking.ShipmentBuilder;
import member1.packing.ShippableItem;
import member1.quoting.CarrierFactory;
import member1.quoting.Quote;
import shared.Address;
import shared.IShipmentRepository;
import shared.Shipment;
import shared.User;

public class RealShipmentBookingService implements IShipmentBookingService {
    private final IShipmentRepository repository;

    public RealShipmentBookingService(IShipmentRepository repository) {
        this.repository = repository;
    }

    @Override
    public Shipment bookShipment(User activeUser, Address sender, Address recipient,
                                 ShippableItem item, CarrierFactory factory, Quote quote) {
        Shipment shipment = new ShipmentBuilder()
                .withMerchant(activeUser)
                .fromSender(sender)
                .toRecipient(recipient)
                .withItems(item)
                .usingCarrier(factory, quote)
                .buildAndReserve();
        repository.save(shipment);
        return shipment;
    }
}