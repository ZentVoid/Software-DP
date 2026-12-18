package proxy;


import model.*;
public interface IPermissionChecker {
    boolean canPerform(User user, String action);
}