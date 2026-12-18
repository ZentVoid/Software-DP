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
import model.Address;
import model.Shipment;
import model.ShipmentStatus;
import java.time.LocalDateTime;
public class DispatchValidationTest {
    private static int passed = 0;
    private static int failed = 0;
    public static void main(String[] args) {
        DispatchValidationHandler addressHandler = new AddressValidationHandler();
        DispatchValidationHandler capacityHandler = new CapacityValidationHandler(100);
        DispatchValidationHandler statusHandler = new ShipmentStatusValidationHandler();
        addressHandler.setNext(capacityHandler).setNext(statusHandler);
        //TEST 1: VALID PICKUP
        System.out.println("\n===== TEST 1: VALID PICKUP =====");
        Shipment shipment1 = createShipment("S001", 50);
        PickupRecord pickup1 = new PickupRecord(shipment1);
        boolean result1 = addressHandler.handle(pickup1);
        System.out.println("Final result: " + result1);
        check("Valid pickup passed validation", result1);
        //TEST 2: EXCEEDS VAN CAPACITY
        System.out.println("\n===== TEST 2: EXCEEDS VAN CAPACITY =====");
        Shipment shipment2 = createShipment("S002", 150);
        PickupRecord pickup2 = new PickupRecord(shipment2);
        boolean result2 = addressHandler.handle(pickup2);
        System.out.println("Final result: " + result2);
        check("Overweight pickup rejected", !result2);
        //TEST 3: DELIVERED SHIPMENT
        System.out.println("\n===== TEST 3: DELIVERED SHIPMENT =====");
        Shipment shipment3 = createShipment("S003", 40);
        shipment3.setStatus(ShipmentStatus.DELIVERED);
        PickupRecord pickup3 = new PickupRecord(shipment3);
        boolean result3 = addressHandler.handle(pickup3);
        System.out.println("Final result: " + result3);
        check("Delivered shipment rejected", !result3);
        //create invoker and connect it with validation chain
        DispatchInvoker invoker = new DispatchInvoker();
        ValidatedDispatchService service = new ValidatedDispatchService(invoker, addressHandler);
        //TEST 4: VALIDATED PICKUP WITH COMMAND PATTERN
        System.out.println("\n===== TEST 4: VALIDATED COMMAND EXECUTION =====");
        Shipment shipment4 = createShipment("S004", 50);
        PickupRecord pickup4 = new PickupRecord(shipment4);
        boolean result4 = service.schedulePickup(pickup4, LocalDateTime.now().plusDays(1));
        System.out.println("Service result: " + result4);
        System.out.println("Pickup status: " + pickup4.getStatus());
        check("Valid request accepted by service", result4);
        check("Schedule command executed", pickup4.getStatus() == PickupRecord.PickupStatus.SCHEDULED);
        check("Command added to undo stack", invoker.getUndoCount() == 1);
        check("Execution recorded in audit log", invoker.getAuditLog().size() == 1);
        //TEST 5: OVERWEIGHT PICKUP THROUGH SERVICE
        System.out.println("\n===== TEST 5: OVERWEIGHT PICKUP THROUGH SERVICE =====");
        Shipment shipment5 = createShipment("S005", 150);
        PickupRecord pickup5 = new PickupRecord(shipment5);
        boolean result5 = service.schedulePickup(pickup5, LocalDateTime.now().plusDays(2));
        System.out.println("Service result: " + result5);
        System.out.println("Pickup status: " + pickup5.getStatus());
        check("Overweight request rejected", !result5);
        check("Schedule command was not executed", pickup5.getStatus() == null);
        check("Undo stack unchanged", invoker.getUndoCount() == 1);
        check("Audit log unchanged", invoker.getAuditLog().size() == 1);
        //TEST 6: DELIVERED SHIPMENT THROUGH SERVICE
        System.out.println("\n===== TEST 6: DELIVERED SHIPMENT THROUGH SERVICE =====");
        Shipment shipment6 = createShipment("S006", 40);
        shipment6.setStatus(ShipmentStatus.DELIVERED);
        PickupRecord pickup6 = new PickupRecord(shipment6);
        boolean result6 = service.schedulePickup(pickup6, LocalDateTime.now().plusDays(3));
        System.out.println("Service result: " + result6);
        check("Delivered shipment rejected", !result6);
        check("Schedule command was not executed", pickup6.getStatus() == null);
        check("Undo stack unchanged", invoker.getUndoCount() == 1);
        check("Audit log unchanged", invoker.getAuditLog().size() == 1);
        //TEST 7: INVALID ADDRESS THROUGH SERVICE
        System.out.println("\n===== TEST 7: INVALID ADDRESS THROUGH SERVICE =====");
        Shipment shipment7 = createShipment("S007", 30);
        shipment7.setSender(null);
        PickupRecord pickup7 = new PickupRecord(shipment7);
        boolean result7 = service.schedulePickup(pickup7, LocalDateTime.now().plusDays(4));
        System.out.println("Service result: " + result7);
        check("Invalid address request rejected", !result7);
        check("Schedule command was not executed", pickup7.getStatus() == null);
        check("Undo stack unchanged", invoker.getUndoCount() == 1);
        check("Audit log unchanged", invoker.getAuditLog().size() == 1);
        //TEST 8: UNDO SUCCESSFUL COMMAND
        System.out.println("\n===== TEST 8: UNDO SUCCESSFUL COMMAND =====");
        invoker.undoLastCommand();
        System.out.println("Pickup status after undo: " + pickup4.getStatus());
        check("Undo restores original pickup status", pickup4.getStatus() == null);
        check("Undo stack is empty", invoker.getUndoCount() == 0);
        check("Undo recorded in audit log", invoker.getAuditLog().size() == 2);
        //print audit log
        System.out.println("\n===== AUDIT LOG =====");
        for (String entry : invoker.getAuditLog()) {
            System.out.println(entry);
        }
        //print summary
        System.out.println("\n===== TEST SUMMARY =====");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("========================");
    }
    private static Shipment createShipment(String id, double weight) {
        Shipment shipment = new Shipment(id, "M001");
        shipment.setSender(new Address("A1", "Sender", "Main Street", "Cairo", "11511", "Egypt"));
        shipment.setRecipient(new Address("A2", "Recipient", "Nile Street", "Giza", "12511", "Egypt"));
        shipment.setTotalWeightKg(weight);
        return shipment;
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