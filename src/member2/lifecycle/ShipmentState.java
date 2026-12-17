package member2.lifecycle;
public interface ShipmentState {
    void reserve(ShipmentContext context);//bconvert elshohna le Reserved
    void pickUp(ShipmentContext context);//confirm estelam elshohna mn elsender
    void startTransit(ShipmentContext context);
    void outForDelivery(ShipmentContext context);
    void deliver(ShipmentContext context);//confirm anhwa deilvered
    void reportException(ShipmentContext context);//record le fe moshkela fe elshohna
    void returnShipment(ShipmentContext context);//tthawel ka mortag3
    default void undoPickUp(ShipmentContext context) {context.rejectTransition("undoPickUp");}
    String getStateName();
}