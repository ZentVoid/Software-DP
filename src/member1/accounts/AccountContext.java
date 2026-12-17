package member1.accounts;

import member1.packing.Parcel;
import member1.packing.ShippableItem;
import member1.quoting.*;
import shared.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AccountContext {
    private final IShipmentRepository repository;
    private final PermissionCheckingProxy bookingService;
    private final List<User> users = new ArrayList<User>();
    private final List<Address> addresses = new ArrayList<Address>();
    private final List<ShippableItem> shippableItems = new ArrayList<ShippableItem>();
    private final List<CarrierFactory> carrierFactories;
    private User currentUser;

    public AccountContext(IShipmentRepository repository) {
        this.repository = repository;
        this.bookingService = new PermissionCheckingProxy(new RealShipmentBookingService(repository));
        this.carrierFactories = Arrays.<CarrierFactory>asList(
                new SwiftPostFactory(),
                new AeroFreightFactory(),
                new EcoCourierFactory()
        );
        seedDefaults();
    }

    private void seedDefaults() {
        User merchant = new User("U1", "Acme Store", Role.MERCHANT);
        users.add(merchant);
        users.add(new User("U2", "Sam Dispatcher", Role.DISPATCH_STAFF));
        users.add(new User("U3", "Lina Customer", Role.CUSTOMER));
        users.add(new User("U4", "System Admin", Role.ADMIN));
        currentUser = merchant;

        addresses.add(new Address("A1", "Acme Warehouse", "100 Market St", "Seattle", "98101", "USA"));
        addresses.add(new Address("A2", "Lina Home", "45 Oak Ave", "Portland", "97201", "USA"));
        addresses.add(new Address("A3", "Downtown Hub", "88 Pine Rd", "San Francisco", "94105", "USA"));

        shippableItems.add(new Parcel("Laptop Box", "Electronics", 2.5, 40, 30, 12));
        shippableItems.add(new Parcel("Ceramic Mug Set", "Fragile Kitchenware", 1.8, 25, 20, 18));
    }

    public IShipmentRepository getRepository() { return repository; }
    public PermissionCheckingProxy getBookingService() { return bookingService; }
    public List<User> getUsers() { return users; }
    public List<Address> getAddresses() { return addresses; }
    public List<ShippableItem> getShippableItems() { return shippableItems; }
    public List<CarrierFactory> getCarrierFactories() { return carrierFactories; }
    public User getCurrentUser() { return currentUser; }
    public void setCurrentUser(User currentUser) { this.currentUser = currentUser; }
}