package store.part_3_employees;

import java.util.Vector;
import store.part_2_auth.Permissions;
import store.common.Employee;
import store.common.InvalidInputException;
import store.common.PermissionDeniedException;
import store.common.Role;
import store.common.StoreException;
import store.part_1_server.ClientHandler;
import store.part_1_server.CommandHandler;
import store.part_1_server.RequestRouter;

/**
 * Connects EmployeeService to the server: one CommandHandler per EMP_* command,
 * registered with Part 1's RequestRouter (Command pattern, lecture 08).
 * Each handler is an anonymous class (lecture 09).
 * <p>
 * The server checks permissions again on every command, even though the client
 * hides options the user may not use (team plan, Part 2 step 6).
 * <p>
 * Permission ASSUMPTIONS (to agree with TeamMember#2):
 * <ul>
 * <li>An admin may do everything, in every branch.</li>
 * <li>A shift manager may add and update cashiers and sellers in their own branch only,
 *     and may not make anyone a shift manager or edit a shift manager's details.</li>
 * <li>EMP_LIST: a regular employee sees only their own branch (requirement 4).</li>
 * </ul>
 */
public class EmployeeModule {
    // Command words. When Part 1 publishes the Protocol class, move these there.
    /** EMP_ADD|id|fullName|phone|bankAccount|branchId|employeeNumber|role */
    public static final String EMP_ADD = "EMP_ADD";
    /** EMP_UPDATE|id|fullName|phone|bankAccount|branchId|employeeNumber|role */
    public static final String EMP_UPDATE = "EMP_UPDATE";
    /** EMP_REMOVE|employeeNumber */
    public static final String EMP_REMOVE = "EMP_REMOVE";
    /** EMP_LIST|branchId */
    public static final String EMP_LIST = "EMP_LIST";

    private EmployeeModule() { }

    /** Registers the four EMP_* commands. Part 1's server calls it once on start. */
    public static void registerAll() {
        RequestRouter router = RequestRouter.getInstance();

        router.register(EMP_ADD, new CommandHandler() {
            public String handle(ClientHandler client, String[] fields) throws StoreException {
                requireAdminOrShiftManager(client);
                Employee e = parseEmployee(fields);
                if (!client.isAdmin()) {
                    checkShiftManagerRules(client, null, e);
                }
                EmployeeService.getInstance().add(e);
                return "created";
            }
        });

        router.register(EMP_UPDATE, new CommandHandler() {
            public String handle(ClientHandler client, String[] fields) throws StoreException {
                requireAdminOrShiftManager(client);
                Employee e = parseEmployee(fields);
                if (!client.isAdmin()) {
                    Employee old = EmployeeService.getInstance().findByNumber(e.getEmployeeNumber());
                    checkShiftManagerRules(client, old, e);
                }
                EmployeeService.getInstance().update(e);
                return "updated";
            }
        });

        router.register(EMP_REMOVE, new CommandHandler() {
            public String handle(ClientHandler client, String[] fields) throws StoreException {
                Permissions.requireAdmin(client);
                checkFieldCount(fields, 2, "EMP_REMOVE|employeeNumber");
                int number = parseInt(fields[1], "Employee number");
                EmployeeService.getInstance().remove(number);
                return "removed";
            }
        });

        router.register(EMP_LIST, new CommandHandler() {
            public String handle(ClientHandler client, String[] fields) throws StoreException {
                Permissions.requireLogin(client);
                checkFieldCount(fields, 2, "EMP_LIST|branchId");
                int branchId = parseInt(fields[1], "Branch id");
                if (!client.isAdmin() && client.getEmployee().getBranchId() != branchId) {
                    throw new PermissionDeniedException("You may see only the employees of your own branch.");
                }
                // Reply: employeeNumber,fullName,role;...  (only these 3 fields, for privacy)
                Vector<Employee> list = EmployeeService.getInstance().getByBranch(branchId);
                StringBuilder sb = new StringBuilder();
                for (Employee e : list) {
                    if (sb.length() > 0) sb.append(';');
                    sb.append(e.getEmployeeNumber()).append(',')
                      .append(e.getFullName()).append(',')
                      .append(e.getRole().name());
                }
                return sb.toString();
            }
        });
    }

    // ---------------------------------------------------------------- helpers

    /** Admin, or a logged-in shift manager. */
    private static void requireAdminOrShiftManager(ClientHandler client) throws PermissionDeniedException {
        if (client.isAdmin()) return;
        Permissions.requireRole(client, Role.SHIFT_MANAGER);
    }

    /**
     * The extra limits for a shift manager (see the class comment).
     *
     * @param old the employee before the change, or null when adding
     * @param e   the new details
     */
    private static void checkShiftManagerRules(ClientHandler client, Employee old, Employee e)
            throws PermissionDeniedException {
        int myBranch = client.getEmployee().getBranchId();
        if (e.getBranchId() != myBranch || (old != null && old.getBranchId() != myBranch)) {
            throw new PermissionDeniedException("A shift manager may manage only employees of their own branch.");
        }
        if (old != null && old.getRole() == Role.SHIFT_MANAGER) {
            throw new PermissionDeniedException("Only an admin may change the details of a shift manager.");
        }
        if (e.getRole() == Role.SHIFT_MANAGER) {
            throw new PermissionDeniedException("Only an admin may give the shift manager role.");
        }
    }

    /**
     * Builds an Employee from fields 1..7 of an EMP_ADD / EMP_UPDATE line.
     * EmployeeService checks the values themselves (digits, lengths, branch).
     */
    private static Employee parseEmployee(String[] f) throws InvalidInputException {
        checkFieldCount(f, 8, f[0] + "|id|fullName|phone|bankAccount|branchId|employeeNumber|role");
        return new Employee(f[1].trim(), f[2].trim(), f[3].trim(), f[4].trim(),
                parseInt(f[5], "Branch id"), parseInt(f[6], "Employee number"), Role.parse(f[7]));
    }

    /** Throws if the line does not have exactly the expected number of fields. */
    static void checkFieldCount(String[] fields, int expected, String usage) throws InvalidInputException {
        if (fields.length != expected) {
            throw new InvalidInputException("Wrong command format. Use: " + usage);
        }
    }

    /** Integer.parseInt that throws a readable InvalidInputException (lecture 03). */
    static int parseInt(String text, String what) throws InvalidInputException {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException(what + " must be a whole number.");
        }
    }
}
