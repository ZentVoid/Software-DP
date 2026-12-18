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
import java.time.LocalDateTime;
public class DispatchLifecycleIntegrationTest {
    private static int passed = 0;
    private static int failed = 0;
    public static void main(String[] args) {
        //create shipment and its state context
        Shipment shipment = new Shipment("S013", "M001");
        ShipmentContext context = new ShipmentContext(shipment);
        //elshipment lazm tkon RESERVED 3shan nkml pickup
        context.reserve();
        //create pickup record
        PickupRecord pickup = new PickupRecord(shipment);
        //create one invoker for all commands
        DispatchInvoker invoker = new DispatchInvoker();
        LocalDateTime pickupTime = LocalDateTime.now().plusDays(1);
        LocalDateTime originalTime = pickup.getScheduledTime();
        System.out.println("========== INITIAL STATE ==========");
        System.out.println("Shipment: " + context.getCurrentStatus());
        System.out.println("Pickup: " + pickup.getStatus());
        //1- Schedule Pickup
        System.out.println("\n========== 1. SCHEDULE PICKUP ==========");
        SchedulePickupCmd scheduleCommand = new SchedulePickupCmd(pickup, pickupTime);
        invoker.executeCommand(scheduleCommand);
        System.out.println("Pickup Status: " + pickup.getStatus());
        System.out.println("Scheduled Time: " + pickup.getScheduledTime());
        check("Pickup was scheduled", pickup.getStatus() == PickupRecord.PickupStatus.SCHEDULED);
        check("Scheduled time was saved", pickupTime.equals(pickup.getScheduledTime()));
        //2- Confirm Pickup
        System.out.println("\n========== 2. CONFIRM PICKUP ==========");
        ConfirmPickupCmd confirmCommand = new ConfirmPickupCmd(pickup);
        invoker.executeCommand(confirmCommand);
        System.out.println("Pickup Status: " + pickup.getStatus());
        check("Pickup was confirmed", pickup.getStatus() == PickupRecord.PickupStatus.CONFIRMED);
        //3- Complete Pickup
        System.out.println("\n========== 3. COMPLETE PICKUP ==========");
        CompletePickupCmd completeCommand = new CompletePickupCmd(pickup, context);
        invoker.executeCommand(completeCommand);
        System.out.println("Shipment Status: " + context.getCurrentStatus());
        System.out.println("Pickup Status: " + pickup.getStatus());
        check("Shipment was picked up", context.getCurrentStatus() == ShipmentStatus.PICKED_UP);
        check("Pickup remains CONFIRMED", pickup.getStatus() == PickupRecord.PickupStatus.CONFIRMED);
        check("All three commands are in undo stack", invoker.getUndoCount() == 3);
        //4- Undo Complete Pickup
        System.out.println("\n========== 4. UNDO COMPLETE PICKUP ==========");
        invoker.undoLastCommand();
        System.out.println("Shipment Status: " + context.getCurrentStatus());
        System.out.println("Pickup Status: " + pickup.getStatus());
        check("Shipment returned to RESERVED", context.getCurrentStatus() == ShipmentStatus.RESERVED);
        check("Pickup remains CONFIRMED", pickup.getStatus() == PickupRecord.PickupStatus.CONFIRMED);
        //5- Undo Confirm Pickup
        System.out.println("\n========== 5. UNDO CONFIRM PICKUP ==========");
        invoker.undoLastCommand();
        System.out.println("Pickup Status: " + pickup.getStatus());
        check("Pickup returned to SCHEDULED", pickup.getStatus() == PickupRecord.PickupStatus.SCHEDULED);
        //6- Undo Schedule Pickup
        System.out.println("\n========== 6. UNDO SCHEDULE PICKUP ==========");
        invoker.undoLastCommand();
        System.out.println("Pickup Status: " + pickup.getStatus());
        System.out.println("Scheduled Time: " + pickup.getScheduledTime());
        check("Pickup returned to original status", pickup.getStatus() == null);
        check("Scheduled time returned to original value", originalTime == null ? pickup.getScheduledTime() == null : originalTime.equals(pickup.getScheduledTime()));
        check("Undo stack is empty", invoker.getUndoCount() == 0);
        //print final audit log
        System.out.println("\n========== AUDIT LOG ==========");
        for (String entry : invoker.getAuditLog()) {
            System.out.println(entry);
        }
        //print tracking history
        System.out.println("\n========== TRACKING HISTORY ==========");
        shipment.getTrackingHistory().forEach(
                event -> System.out.println(event.getStatus())
        );
        //print summary
        System.out.println("\n========== TEST SUMMARY ==========");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("==================================");
    }
    private static void check(String testName, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + testName);
        } else {
            failed++;
            System.out.println("[FAIL] " + testName);
        }
    }
}