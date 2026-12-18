package proxy;

import builder.ShipmentBuilder;
import composite.ShippableItem;
import abstractfactory.CarrierFactory;
import decorator.Quote;
import model.Address;
import repository.IShipmentRepository;
import model.Shipment;
import model.User;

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