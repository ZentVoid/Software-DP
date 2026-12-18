package repository;


import model.*;
import java.util.List;
import java.util.Optional;

public interface IShipmentRepository {
    void save(Shipment shipment);
    Optional<Shipment> findById(String id);
    List<Shipment> findAll();
}