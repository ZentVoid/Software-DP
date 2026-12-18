package repository;


import model.*;
import java.util.*;

public class InMemoryShipmentRepository implements IShipmentRepository {
    private final Map<String, Shipment> store = new LinkedHashMap<String, Shipment>();

    @Override
    public void save(Shipment shipment) {
        store.put(shipment.getId(), shipment);
    }

    @Override
    public Optional<Shipment> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Shipment> findAll() {
        return new ArrayList<Shipment>(store.values());
    }
}