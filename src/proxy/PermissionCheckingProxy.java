package proxy;

import composite.ShippableItem;
import abstractfactory.CarrierFactory;
import decorator.Quote;
import model.*;
import repository.*;
import proxy.IPermissionChecker;

public class PermissionCheckingProxy implements IShipmentBookingService, IPermissionChecker {
    private final IShipmentBookingService realService;

    public PermissionCheckingProxy(IShipmentBookingService realService) {
        this.realService = realService;
    }

    @Override
    public boolean canPerform(User user, String action) {
        if (user == null) return false;
        Role role = user.getRole();
        switch (action) {
            case "BOOK_SHIPMENT":
            case "CREATE_PARCEL":
                return role == Role.MERCHANT || role == Role.ADMIN;
            case "MANAGE_ADDRESS":
                return role == Role.MERCHANT || role == Role.CUSTOMER || role == Role.ADMIN;
            case "DISPATCH_PICKUP":
                return role == Role.DISPATCH_STAFF || role == Role.ADMIN;
            case "FILE_RETURN":
                return role == Role.CUSTOMER || role == Role.MERCHANT || role == Role.ADMIN;
            default:
                return role == Role.ADMIN;
        }
    }

    @Override
    public Shipment bookShipment(User activeUser, Address sender, Address recipient,
                                 ShippableItem item, CarrierFactory factory, Quote quote) {
        if (!canPerform(activeUser, "BOOK_SHIPMENT")) {
            throw new SecurityException("Access Denied: Role " +
                    (activeUser == null ? "NONE" : activeUser.getRole()) +
                    " cannot reserve/book shipments. Switch to MERCHANT or ADMIN.");
        }
        return realService.bookShipment(activeUser, sender, recipient, item, factory, quote);
    }
}