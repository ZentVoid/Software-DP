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
public class StatePatternTest {
    public static void main(String[] args) {
        Shipment shipment = new Shipment("S001", "M001");
        ShipmentContext context = new ShipmentContext(shipment);
        System.out.println("Initial: " + context.getCurrentStatus());
        context.reserve();
        System.out.println("After reserve: " + context.getCurrentStatus());
        context.pickUp();
        System.out.println("After pickup: " + context.getCurrentStatus());
        context.startTransit();
        System.out.println("After transit: " + context.getCurrentStatus());
        context.outForDelivery();
        System.out.println("After out for delivery: " + context.getCurrentStatus());
        context.deliver();
        System.out.println("After delivery: " + context.getCurrentStatus());
        System.out.println("Tracking events: " + shipment.getTrackingHistory().size());
        try {
            context.pickUp();
        } catch (IllegalStateException e) {
            System.out.println("Invalid transition rejected: " + e.getMessage());
        }
    }
}