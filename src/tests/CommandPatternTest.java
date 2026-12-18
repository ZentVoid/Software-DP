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
import model.Shipment;
import java.time.LocalDateTime;
public class CommandPatternTest {
    public static void main(String[] args) {
        Shipment shipment = new Shipment("S002", "M001");
        PickupRecord pickup = new PickupRecord(shipment);
        DispatchInvoker invoker = new DispatchInvoker();
        LocalDateTime firstTime = LocalDateTime.now().plusDays(1);
        LocalDateTime secondTime = LocalDateTime.now().plusDays(2);
        System.out.println("Initial: " + pickup);
        // Schedule Pickup
        invoker.executeCommand(new SchedulePickupCmd(pickup, firstTime));
        System.out.println("After schedule: " + pickup);
        // Confirm Pickup
        invoker.executeCommand(new ConfirmPickupCmd(pickup));
        System.out.println("After confirm: " + pickup);
        // Reschedule Pickup
        invoker.executeCommand(new ReschedulePickupCmd(pickup, secondTime));
        System.out.println("After reschedule: " + pickup);
        // Undo Reschedule
        invoker.undoLastCommand();
        System.out.println("After undo reschedule: " + pickup);
        // Cancel Pickup
        invoker.executeCommand(new CancelPickupCmd(pickup));
        System.out.println("After cancel: " + pickup);
        // Undo Cancel
        invoker.undoLastCommand();
        System.out.println("After undo cancel: " + pickup);
        // Display Audit Log
        System.out.println("\n--- AUDIT LOG ---");
        for (String entry : invoker.getAuditLog()) {
            System.out.println(entry);
        }
    }
}