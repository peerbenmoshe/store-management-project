package store.part_3_employees;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Vector;
import store.part_2_auth.Permissions;
import store.common.Branch;
import store.common.InvalidInputException;
import store.common.NotFoundException;
import store.common.PermissionDeniedException;
import store.common.Role;
import store.common.StoreException;
import store.part_4_inventory.InventoryService;
import store.part_1_server.ClientHandler;
import store.part_1_server.CommandHandler;
import store.part_1_server.RequestRouter;

/**
 * Connects ReportService to the server: one CommandHandler per REPORT_* command
 * (Command pattern, lecture 08). Only an admin or a shift manager may ask for reports.
 * <p>
 * The protocol sends a report as one field with its lines joined by ';'.
 * <p>
 * ASSUMPTION (to agree with TeamMember#2): a shift manager may ask for the daily report
 * of their own branch only. REPORT_BRANCH shows only branch totals, so shift managers
 * may see it for all branches.
 */
public class ReportModule {
    // Command words. When Part 1 publishes the Protocol class, move these there.
    /** REPORT_BRANCH */
    public static final String REPORT_BRANCH = "REPORT_BRANCH";
    /** REPORT_PRODUCTS|sku,sku,... */
    public static final String REPORT_PRODUCTS = "REPORT_PRODUCTS";
    /** REPORT_CATEGORIES|cat,cat,... */
    public static final String REPORT_CATEGORIES = "REPORT_CATEGORIES";
    /** REPORT_DAILY|branchId|date */
    public static final String REPORT_DAILY = "REPORT_DAILY";

    private ReportModule() { }

    /** Registers the four REPORT_* commands. Part 1's server calls it once on start. */
    public static void registerAll() {
        RequestRouter router = RequestRouter.getInstance();

        router.register(REPORT_BRANCH, new CommandHandler() {
            public String handle(ClientHandler client, String[] fields) throws StoreException {
                requireAdminOrShiftManager(client);
                return toOneField(ReportService.getInstance().salesByBranch());
            }
        });

        router.register(REPORT_PRODUCTS, new CommandHandler() {
            public String handle(ClientHandler client, String[] fields) throws StoreException {
                requireAdminOrShiftManager(client);
                return toOneField(ReportService.getInstance().salesByProducts(splitList(fields)));
            }
        });

        router.register(REPORT_CATEGORIES, new CommandHandler() {
            public String handle(ClientHandler client, String[] fields) throws StoreException {
                requireAdminOrShiftManager(client);
                return toOneField(ReportService.getInstance().salesByCategories(splitList(fields)));
            }
        });

        router.register(REPORT_DAILY, new CommandHandler() {
            public String handle(ClientHandler client, String[] fields) throws StoreException {
                requireAdminOrShiftManager(client);
                EmployeeModule.checkFieldCount(fields, 3, "REPORT_DAILY|branchId|yyyy-MM-dd");
                int branchId = EmployeeModule.parseInt(fields[1], "Branch id");
                if (!client.isAdmin() && client.getEmployee().getBranchId() != branchId) {
                    throw new PermissionDeniedException("You may see the daily report of your own branch only.");
                }
                checkBranchExists(branchId);
                LocalDate date;
                try {
                    date = LocalDate.parse(fields[2].trim());     // yyyy-MM-dd (lecture 06)
                } catch (DateTimeParseException e) {
                    throw new InvalidInputException("Date must look like 2026-12-31.");
                }
                return toOneField(ReportService.getInstance().dailyReport(branchId, date));
            }
        });
    }

    /** Admin, or a logged-in shift manager. */
    private static void requireAdminOrShiftManager(ClientHandler client) throws PermissionDeniedException {
        if (client.isAdmin()) return;
        Permissions.requireRole(client, Role.SHIFT_MANAGER);
    }

    /** Throws if there is no such branch, so a typing mistake does not look like a day with no sales. */
    private static void checkBranchExists(int branchId) throws NotFoundException {
        for (Branch b : InventoryService.getInstance().getAllBranches()) {
            if (b.getId() == branchId) return;
        }
        throw new NotFoundException("Branch " + branchId + " does not exist.");
    }

    /**
     * Field 1 is a list "a,b,c" (may be missing or empty, which means "all").
     *
     * @return the values in a Vector
     */
    private static Vector<String> splitList(String[] fields) {
        Vector<String> result = new Vector<String>();
        if (fields.length < 2) return result;
        String[] parts = fields[1].split(",");
        for (String p : parts) {
            if (p.trim().length() > 0) result.add(p.trim());
        }
        return result;
    }

    /** Joins the report's lines with ';' and removes '|' so it is one protocol field. */
    private static String toOneField(String report) {
        String text = report.replace('|', ' ').replace(';', ' ');
        if (text.endsWith("\n")) text = text.substring(0, text.length() - 1);
        return text.replace('\n', ';');
    }
}
