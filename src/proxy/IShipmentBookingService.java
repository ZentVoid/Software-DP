package proxy;

import composite.ShippableItem;
import abstractfactory.CarrierFactory;
import decorator.Quote;
import model.Address;
import model.Shipment;
import model.User;

public interface IShipmentBookingService {
    Shipment bookShipment(User activeUser, Address sender, Address recipient,
                          ShippableItem item, CarrierFactory factory, Quote quote);
}