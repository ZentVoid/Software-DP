package tests;

import abstractfactory.*;
import adapter.*;
import builder.*;
import chainofresponsibility.*;
import command.*;
import composite.*;
import decorator.*;
import model.*;
import observer.*;
import proxy.*;
import reports.*;
import repository.*;
import state.*;
import strategy.*;
import ui.*;
import state.ShipmentContext;
import model.Shipment;
import model.ShipmentStatus;
public class CompletePickupCommandTest {
    public static void main(String[] args) {
        Shipment shipment = new Shipment("S005", "M001");
        ShipmentContext context = new ShipmentContext(shipment);
        context.reserve();
        PickupRecord pickup = new PickupRecord(shipment);
        pickup.setStatus(PickupRecord.PickupStatus.CONFIRMED);
        CompletePickupCmd command = new CompletePickupCmd(pickup, context);
        System.out.println("Before Execute: " + context.getCurrentStatus());
        command.execute();
        System.out.println("After Execute: " + context.getCurrentStatus());
        command.undo();
        System.out.println("After Undo: " + context.getCurrentStatus());
        System.out.println("\n--- TRACKING HISTORY ---");
        for (int i = 0; i < shipment.getTrackingHistory().size(); i++) {
            System.out.println(shipment.getTrackingHistory().get(i).getStatus());
        }
    }
}