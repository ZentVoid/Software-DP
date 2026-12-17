package member1.accounts;

import member1.packing.ShippableItem;
import member1.quoting.CarrierFactory;
import member1.quoting.Quote;
import shared.Address;
import shared.Shipment;
import shared.User;

public interface IShipmentBookingService {
    Shipment bookShipment(User activeUser, Address sender, Address recipient,
                          ShippableItem item, CarrierFactory factory, Quote quote);
}