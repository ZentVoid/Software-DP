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
public class CompletePickupInvokerTest {
    public static void main(String[] args) {
        // Create shipment
        Shipment shipment = new Shipment("S006", "M001");
        // Move shipment to RESERVED
        ShipmentContext context = new ShipmentContext(shipment);
        context.reserve();
        // Create and confirm pickup
        PickupRecord pickup = new PickupRecord(shipment);
        pickup.setStatus(PickupRecord.PickupStatus.CONFIRMED);
        // Create command and invoker
        CompletePickupCmd command = new CompletePickupCmd(pickup, context);
        DispatchInvoker invoker = new DispatchInvoker();
        System.out.println("Initial Status: " + context.getCurrentStatus());
        // Execute command through Invoker
        invoker.executeCommand(command);
        System.out.println("After Execute: " + context.getCurrentStatus());
        System.out.println("Undo Stack Size: " + invoker.getUndoCount());
        // Undo last command through Invoker
        invoker.undoLastCommand();
        System.out.println("After Undo: " + context.getCurrentStatus());
        System.out.println("Undo Stack Size: " + invoker.getUndoCount());
        // Display audit log
        System.out.println("\n--- AUDIT LOG ---");
        for (String entry : invoker.getAuditLog()) {
            System.out.println(entry);
        }
        // Display tracking history
        System.out.println("\n--- TRACKING HISTORY ---");
        shipment.getTrackingHistory().forEach(event -> System.out.println(event.getStatus()));
    }
}
