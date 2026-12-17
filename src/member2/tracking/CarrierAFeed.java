package member2.tracking;
public class CarrierAFeed {
    public String fetchTrackingData() {
        return "tracking_code,current_status,location,message,exception\n" + "TRK001,IN_TRANSIT,Cairo,Shipment is in transit,false";
    }
}
