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

public class DispatchRescheduleCancelIntegrationTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        //create shipment and context
        Shipment shipment = new Shipment("S014", "M001");
        ShipmentContext context = new ShipmentContext(shipment);

        context.reserve();

        //create pickup record
        PickupRecord pickup = new PickupRecord(shipment);

        //save original values
        LocalDateTime originalTime = pickup.getScheduledTime();

        LocalDateTime firstTime = LocalDateTime.now().plusDays(1);
        LocalDateTime newTime = LocalDateTime.now().plusDays(3);

        //one invoker for all commands
        DispatchInvoker invoker = new DispatchInvoker();

        System.out.println("========== INITIAL STATE ==========");
        System.out.println("Shipment: " + context.getCurrentStatus());
        System.out.println("Pickup: " + pickup.getStatus());

        //1- Schedule Pickup
        System.out.println("\n========== 1. SCHEDULE PICKUP ==========");

        invoker.executeCommand(
                new SchedulePickupCmd(pickup, firstTime)
        );

        System.out.println("Pickup Status: " + pickup.getStatus());
        System.out.println("Pickup Time: " + pickup.getScheduledTime());

        check(
                "Pickup is SCHEDULED",
                pickup.getStatus() == PickupRecord.PickupStatus.SCHEDULED
        );

        check(
                "First pickup time was saved",
                firstTime.equals(pickup.getScheduledTime())
        );

        //2- Confirm Pickup
        System.out.println("\n========== 2. CONFIRM PICKUP ==========");

        invoker.executeCommand(
                new ConfirmPickupCmd(pickup)
        );

        System.out.println("Pickup Status: " + pickup.getStatus());

        check(
                "Pickup is CONFIRMED",
                pickup.getStatus() == PickupRecord.PickupStatus.CONFIRMED
        );

        //3- Reschedule Pickup
        System.out.println("\n========== 3. RESCHEDULE PICKUP ==========");

        invoker.executeCommand(
                new ReschedulePickupCmd(pickup, newTime)
        );

        System.out.println("Pickup Status: " + pickup.getStatus());
        System.out.println("New Pickup Time: " + pickup.getScheduledTime());

        check(
                "Rescheduled pickup returns to SCHEDULED",
                pickup.getStatus() == PickupRecord.PickupStatus.SCHEDULED
        );

        check(
                "New pickup time was saved",
                newTime.equals(pickup.getScheduledTime())
        );

        //4- Cancel Pickup
        System.out.println("\n========== 4. CANCEL PICKUP ==========");

        invoker.executeCommand(
                new CancelPickupCmd(pickup)
        );

        System.out.println("Pickup Status: " + pickup.getStatus());

        check(
                "Pickup is CANCELLED",
                pickup.getStatus() == PickupRecord.PickupStatus.CANCELLED
        );

        check(
                "Four commands are in undo stack",
                invoker.getUndoCount() == 4
        );

        //5- Undo Cancel
        System.out.println("\n========== 5. UNDO CANCEL ==========");

        invoker.undoLastCommand();

        System.out.println("Pickup Status: " + pickup.getStatus());

        check(
                "Undo Cancel restores SCHEDULED status",
                pickup.getStatus() == PickupRecord.PickupStatus.SCHEDULED
        );

        check(
                "Rescheduled time is preserved",
                newTime.equals(pickup.getScheduledTime())
        );

        //6- Undo Reschedule
        System.out.println("\n========== 6. UNDO RESCHEDULE ==========");

        invoker.undoLastCommand();

        System.out.println("Pickup Status: " + pickup.getStatus());
        System.out.println("Pickup Time: " + pickup.getScheduledTime());

        check(
                "Undo Reschedule restores CONFIRMED status",
                pickup.getStatus() == PickupRecord.PickupStatus.CONFIRMED
        );

        check(
                "Undo Reschedule restores original scheduled time",
                firstTime.equals(pickup.getScheduledTime())
        );

        //7- Undo Confirm
        System.out.println("\n========== 7. UNDO CONFIRM ==========");

        invoker.undoLastCommand();

        System.out.println("Pickup Status: " + pickup.getStatus());

        check(
                "Undo Confirm restores SCHEDULED status",
                pickup.getStatus() == PickupRecord.PickupStatus.SCHEDULED
        );

        //8- Undo Schedule
        System.out.println("\n========== 8. UNDO SCHEDULE ==========");

        invoker.undoLastCommand();

        System.out.println("Pickup Status: " + pickup.getStatus());
        System.out.println("Pickup Time: " + pickup.getScheduledTime());

        check(
                "Undo Schedule restores original status",
                pickup.getStatus() == null
        );

        check(
                "Undo Schedule restores original time",
                originalTime == null
                        ? pickup.getScheduledTime() == null
                        : originalTime.equals(pickup.getScheduledTime())
        );

        check(
                "Undo stack is empty",
                invoker.getUndoCount() == 0
        );

        //verify shipment state
        check(
                "Shipment remains RESERVED",
                context.getCurrentStatus() == ShipmentStatus.RESERVED
        );

        //print audit log
        System.out.println("\n========== AUDIT LOG ==========");

        for (String entry : invoker.getAuditLog()) {
            System.out.println(entry);
        }

        //print tracking history
        System.out.println("\n========== TRACKING HISTORY ==========");

        shipment.getTrackingHistory().forEach(
                event -> System.out.println(event.getStatus())
        );

        //summary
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