package member2.dispatch;
public abstract class DispatchValidationHandler {
    private DispatchValidationHandler successor;
    //PickupNotNullHandler --> AddressValidationHandler --> CustomerValidationHandler
    public DispatchValidationHandler setNext(DispatchValidationHandler next) {
        this.successor = next;
        return next;
    }
    public final boolean handle(PickupRecord pickup) {
        if (!canHandle(pickup)) {
            return false;//malosh da3y ykml la'eno da elmain validation w lazm yvalid fe kolo
        }
        if (successor != null) {
            return successor.handle(pickup);
        }
        return true;
    }
    protected abstract boolean canHandle(PickupRecord pickup);
}
