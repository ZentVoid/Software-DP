package command;

import command.*;
import chainofresponsibility.*;
import java.time.LocalDateTime;

public class ValidatedDispatchService {
    private final DispatchInvoker invoker;
    private final DispatchValidationHandler validationChain;

    public ValidatedDispatchService(DispatchInvoker invoker, DispatchValidationHandler validationChain) {
        if (invoker == null || validationChain == null) {
            throw new IllegalArgumentException("Invoker and validation chain are required.");
        }
        this.invoker = invoker;
        this.validationChain = validationChain;
    }

    public boolean schedulePickup(PickupRecord pickup, LocalDateTime scheduledTime) {
        if (!validationChain.handle(pickup)) {
            return false;
        }
        SchedulePickupCmd command = new SchedulePickupCmd(pickup, scheduledTime);
        invoker.executeCommand(command);
        return true;
    }

    public String getLastFailureReason() {
        return validationChain.getLastFailureReason();
    }
}