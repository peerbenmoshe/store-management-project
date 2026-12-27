package store.part_2_auth;


import store.common.Employee;
import store.common.PermissionDeniedException;
import store.common.Role;
import store.part_1_server.ClientHandler;

/**
 * Checks on the server what a connected user may do (requirement 4).
 * Every method does nothing if the action is allowed, and throws if it is not.
 */
public class Permissions {

    /** Not used: all the methods are static. */
    private Permissions() {}

    /**
     * Allows only a logged-in user.
     *
     * @param c the connection that sent the command
     * @throws PermissionDeniedException if nobody is logged in on this connection
     */
    public static void requireLogin(ClientHandler c) throws PermissionDeniedException {
        if(c.getEmployee() == null){
            throw new PermissionDeniedException("Please log in first.");
        }
    }

    /**
     * Allows only an admin.
     *
     * @param c the connection that sent the command
     * @throws PermissionDeniedException if the user is not logged in or is not an admin
     */
    public static void requireAdmin(ClientHandler c) throws PermissionDeniedException {
        requireLogin(c);
        if(!c.isAdmin()){
            throw new PermissionDeniedException("Only an admin may do this action.");
        }
    }

    /**
     * Allows only a user whose role is in the list. It checks the role only:
     * an admin needs one of the roles too.
     *
     * @param c       the connection that sent the command
     * @param allowed one or more roles that may do the action
     * @throws PermissionDeniedException if the user is not logged in or has another role
     */
    public static void requireRole(ClientHandler c, Role... allowed) throws PermissionDeniedException {
        requireLogin(c);
        Employee employee = c.getEmployee();
        for (Role r : allowed){
            if(employee.getRole() == r){
                return;
            }
        }
        throw new PermissionDeniedException("Your role (" + employee.getRole().getDisplayName() + ") is not allowed to do this action.");
    }
}
