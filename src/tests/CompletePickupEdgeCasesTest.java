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
public class CompletePickupEdgeCasesTest {
    private static int passed = 0;
    private static int failed = 0;
    public static void main(String[] args) {
        testUnconfirmedPickup();
        testWrongShipmentState();
        testDoubleExecution();
        testMismatchedShipment();
        testUndoAfterStateChanged();
        System.out.println("\n========== TEST SUMMARY ==========");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("==================================");
    }
    //test eno mynf3sh nkml pickup lw elappointment lesa msh confirmed
    private static void testUnconfirmedPickup() {
        System.out.println("\nTEST 1: Unconfirmed Pickup");
        Shipment shipment = new Shipment("S007", "M001");
        ShipmentContext context = new ShipmentContext(shipment);
        context.reserve();
        PickupRecord pickup = new PickupRecord(shipment);
        pickup.setStatus(PickupRecord.PickupStatus.SCHEDULED);
        CompletePickupCmd command = new CompletePickupCmd(pickup, context);
        DispatchInvoker invoker = new DispatchInvoker();
        expectException("Reject unconfirmed pickup", () -> invoker.executeCommand(command), IllegalStateException.class);
        check("Shipment remains RESERVED", context.getCurrentStatus() == ShipmentStatus.RESERVED);
        check("Undo stack remains empty", invoker.getUndoCount() == 0);
        check("Audit log remains empty", invoker.getAuditLog().isEmpty());
    }
    //test eno mynf3sh nkml pickup lw elshipment msh RESERVED
    private static void testWrongShipmentState() {
        System.out.println("\nTEST 2: Wrong Shipment State");
        Shipment shipment = new Shipment("S008", "M001");
        ShipmentContext context = new ShipmentContext(shipment);
        PickupRecord pickup = new PickupRecord(shipment);
        pickup.setStatus(PickupRecord.PickupStatus.CONFIRMED);
        CompletePickupCmd command = new CompletePickupCmd(pickup, context);
        DispatchInvoker invoker = new DispatchInvoker();
        expectException("Reject pickup when shipment is CREATED", () -> invoker.executeCommand(command), IllegalStateException.class);
        check("Shipment remains CREATED", context.getCurrentStatus() == ShipmentStatus.CREATED);
        check("Undo stack remains empty", invoker.getUndoCount() == 0);
    }
    //test eno mynf3sh n execute nafs elcommand aktar mn mara
    private static void testDoubleExecution() {
        System.out.println("\nTEST 3: Double Execution");
        Shipment shipment = new Shipment("S009", "M001");
        ShipmentContext context = new ShipmentContext(shipment);
        context.reserve();
        PickupRecord pickup = new PickupRecord(shipment);
        pickup.setStatus(PickupRecord.PickupStatus.CONFIRMED);
        CompletePickupCmd command = new CompletePickupCmd(pickup, context);
        DispatchInvoker invoker = new DispatchInvoker();
        invoker.executeCommand(command);
        expectException("Reject executing the same command twice", () -> invoker.executeCommand(command), IllegalStateException.class);
        check(
                "Shipment remains PICKED_UP",
                context.getCurrentStatus() == ShipmentStatus.PICKED_UP
        );

        check(
                "Only one command exists in undo stack",
                invoker.getUndoCount() == 1
        );

        check(
                "Only one successful execution is logged",
                invoker.getAuditLog().size() == 1
        );

        invoker.undoLastCommand();

        check(
                "Original command can still be undone",
                context.getCurrentStatus() == ShipmentStatus.RESERVED
        );
    }

    //test eno mynf3sh elpickup ykon bta3 shipment w elcontext bta3 shipment tany
    private static void testMismatchedShipment() {

        System.out.println("\nTEST 4: Mismatched Shipment");

        Shipment shipmentA = new Shipment("S010", "M001");
        Shipment shipmentB = new Shipment("S011", "M001");

        ShipmentContext contextA = new ShipmentContext(shipmentA);

        PickupRecord pickupB = new PickupRecord(shipmentB);
        pickupB.setStatus(PickupRecord.PickupStatus.CONFIRMED);

        expectException(
                "Reject pickup and context mismatch",
                () -> new CompletePickupCmd(pickupB, contextA),
                IllegalArgumentException.class
        );
    }
    //test eno mynf3sh n undo pickup b3d ma elshipment tghyr state b3dha
    private static void testUndoAfterStateChanged() {
        System.out.println("\nTEST 5: Undo After State Changed");
        Shipment shipment = new Shipment("S012", "M001");
        ShipmentContext context = new ShipmentContext(shipment);
        context.reserve();
        PickupRecord pickup = new PickupRecord(shipment);
        pickup.setStatus(PickupRecord.PickupStatus.CONFIRMED);
        CompletePickupCmd command = new CompletePickupCmd(pickup, context);
        DispatchInvoker invoker = new DispatchInvoker();
        invoker.executeCommand(command);
        //elshipment b3d elpickup d5lt IN_TRANSIT
        context.startTransit();
        expectException("Reject undo after shipment entered IN_TRANSIT", () -> invoker.undoLastCommand(), IllegalStateException.class);
        check("Shipment remains IN_TRANSIT", context.getCurrentStatus() == ShipmentStatus.IN_TRANSIT);
        check("Failed undo does not remove command from stack",invoker.getUndoCount() == 1);
        check("Failed undo is not added to audit log", invoker.getAuditLog().size() == 1);
    }
    private static void expectException(String testName, Runnable action, Class<? extends RuntimeException> expectedException) {
        try {
            action.run();
            failed++;
            System.out.println("[FAIL] " + testName + " - No exception was thrown.");

        } catch (RuntimeException exception) {
            if (expectedException.isInstance(exception)) {
                passed++;
                System.out.println("[PASS] " + testName);
            } else {
                failed++;
                System.out.println("[FAIL] " + testName + " - Unexpected exception: " + exception.getClass().getSimpleName());
            }
        }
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