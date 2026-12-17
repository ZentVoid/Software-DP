package shared;

public interface IPermissionChecker {
    boolean canPerform(User user, String action);
}