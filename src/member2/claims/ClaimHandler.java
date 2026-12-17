package member2.claims;
public abstract class ClaimHandler {
    //Claims Validation Chain :
    //ReturnWindowHandler (hal elrequest et'dem khelal el 30 Days)-->EligibilityStateHandler (hal elshohna tesmah blReturn aw Claim)-->EvidenceCheckHandler (hal fe Evidence lw Amount>25$)-->ClaimSettlementHandler (elapprove 3la elrequest w tnfez elsettlement)
    private ClaimHandler successor;
    public ClaimHandler setNext(ClaimHandler next) {
        this.successor = next;
        return next;
    }
    public final boolean handle(ClaimRequest request) {
        if (!canHandle(request)) {
            return false;
        }
        if (successor != null) {
            return successor.handle(request);//lw elhandeler elhaly negh w feh b3do bnb3tlo nfs elrequest
        }
        return true;
    }
    protected abstract boolean canHandle(ClaimRequest request);
}
