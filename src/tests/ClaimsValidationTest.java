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

public class ClaimsValidationTest {
    public static void main(String[] args) {
        System.out.println("===== TEST 1: VALID RETURN =====");
        Shipment shipment1 = createShipment("S101", ShipmentStatus.DELIVERED);
        ShipmentContext context1 = new ShipmentContext(shipment1);
        ClaimRequest request1 = new ClaimRequest(shipment1, ClaimType.RETURN, 20, false, LocalDateTime.now());
        boolean result1 = createChain(context1).handle(request1);
        System.out.println("Final result: " + result1);
        System.out.println("Shipment status: " + context1.getCurrentStatus());

        System.out.println("\n===== TEST 2: EVIDENCE REQUIRED =====");
        Shipment shipment2 = createShipment("S102", ShipmentStatus.DELIVERED);
        ShipmentContext context2 = new ShipmentContext(shipment2);
        ClaimRequest request2 = new ClaimRequest(shipment2, ClaimType.DAMAGED, 50, false, LocalDateTime.now());
        boolean result2 = createChain(context2).handle(request2);
        System.out.println("Final result: " + result2);
        System.out.println("Shipment status: " + context2.getCurrentStatus());

        System.out.println("\n===== TEST 3: OUTSIDE RETURN WINDOW =====");
        Shipment shipment3 = createShipment("S103", ShipmentStatus.DELIVERED);
        ShipmentContext context3 = new ShipmentContext(shipment3);
        ClaimRequest request3 = new ClaimRequest(shipment3, ClaimType.RETURN, 15, false, LocalDateTime.now().plusDays(31));
        boolean result3 = createChain(context3).handle(request3);
        System.out.println("Final result: " + result3);
        System.out.println("Shipment status: " + context3.getCurrentStatus());

        System.out.println("\n===== TEST 4: INELIGIBLE SHIPMENT STATUS =====");
        Shipment shipment4 = createShipment("S104", ShipmentStatus.DELIVERED);
        ShipmentContext context4 = new ShipmentContext(shipment4);
        ClaimRequest request4 = new ClaimRequest(shipment4, ClaimType.LOST, 20, false, LocalDateTime.now());
        boolean result4 = createChain(context4).handle(request4);
        System.out.println("Final result: " + result4);
        System.out.println("Shipment status: " + context4.getCurrentStatus());

        System.out.println("\n===== TEST 5: VALID CLAIM WITH EVIDENCE =====");
        Shipment shipment5 = createShipment("S105", ShipmentStatus.DELIVERED);
        ShipmentContext context5 = new ShipmentContext(shipment5);
        ClaimRequest request5 = new ClaimRequest(shipment5, ClaimType.DAMAGED, 50, true, LocalDateTime.now());
        boolean result5 = createChain(context5).handle(request5);
        System.out.println("Final result: " + result5);
        System.out.println("Shipment status: " + context5.getCurrentStatus());
        System.out.println("\n===== TEST 6: VALID RETURN FROM EXCEPTION =====");
        Shipment shipment6 = createShipment("S106", ShipmentStatus.EXCEPTION);
        ShipmentContext context6 = new ShipmentContext(shipment6);
        ClaimRequest request6 = new ClaimRequest(shipment6, ClaimType.RETURN, 20, false, LocalDateTime.now());
        boolean result6 = createChain(context6).handle(request6);
        System.out.println("Final result: " + result6);
        System.out.println("Shipment status: " + context6.getCurrentStatus());
    }

    private static ClaimHandler createChain(ShipmentContext context) {
        ClaimHandler returnWindowHandler = new ReturnWindowHandler();
        ClaimHandler eligibilityHandler = new EligibilityStateHandler();
        ClaimHandler evidenceHandler = new EvidenceCheckHandler();
        ClaimHandler settlementHandler = new StateAwareClaimSettlementHandler(context);
        returnWindowHandler.setNext(eligibilityHandler).setNext(evidenceHandler).setNext(settlementHandler);
        return returnWindowHandler;
    }

    private static Shipment createShipment(String id, ShipmentStatus status) {
        Shipment shipment = new Shipment(id, "M001");
        shipment.setStatus(status);
        return shipment;
    }
}