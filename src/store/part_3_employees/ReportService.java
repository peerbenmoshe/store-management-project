package store.part_3_employees;

import java.time.LocalDate;
import java.util.Vector;
import store.common.Branch;
import store.part_4_inventory.InventoryService;

/**
 * Builds the four sales reports (requirement 7). Singleton (lecture 08).
 * <p>
 * Each method takes a copy of the sales from TeamMember#4 (getSalesCopy), so a report
 * never holds a lock while it counts and sales can continue at the same time
 * (lecture 09). Each call creates its own Report object, so two clients can build
 * reports at once without sharing anything; no synchronized is needed here.
 * <p>
 * Owner: TeamMember#3. Public methods are fixed by the Team API.
 */
public class ReportService {
    private static ReportService instance;

    private ReportService() { }

    /** @return the single ReportService */
    public static synchronized ReportService getInstance() {
        if (instance == null) instance = new ReportService();
        return instance;
    }

    /** @return the "sales by branch" report as text (lines separated by "\n") */
    public String salesByBranch() {
        InventoryService inv = InventoryService.getInstance();
        Report r = new SalesByBranchReport(inv.getSalesCopy(), inv.getAllBranches());
        return r.generate();
    }

    /**
     * @param skus the chosen product SKUs; null or empty means all products
     * @return the "sales by product" report as text
     */
    public String salesByProducts(Vector<String> skus) {
        InventoryService inv = InventoryService.getInstance();
        Report r = new SalesByProductsReport(inv.getSalesCopy(), inv.getAllProducts(), clean(skus, true));
        return r.generate();
    }

    /**
     * @param categories the chosen categories; null or empty means all categories
     * @return the "sales by category" report as text
     */
    public String salesByCategories(Vector<String> categories) {
        InventoryService inv = InventoryService.getInstance();
        Report r = new SalesByCategoriesReport(inv.getSalesCopy(), inv.getAllProducts(), clean(categories, false));
        return r.generate();
    }

    /**
     * @param branchId the branch
     * @param date     the day
     * @return the daily report of that branch and day as text
     */
    public String dailyReport(int branchId, LocalDate date) {
        InventoryService inv = InventoryService.getInstance();
        String name = "(unknown branch)";
        for (Branch b : inv.getAllBranches()) {
            if (b.getId() == branchId) name = b.getName();
        }
        Report r = new DailyReport(inv.getSalesCopy(), branchId, name, date);
        return r.generate();
    }

    /**
     * Trims every value, drops empty ones and duplicates, and optionally upper-cases.
     * Works on a new Vector, so the caller's list is not changed.
     */
    private static Vector<String> clean(Vector<String> values, boolean upperCase) {
        Vector<String> result = new Vector<String>();
        if (values == null) return result;
        for (String v : values) {
            if (v == null) continue;
            String t = v.trim();
            if (upperCase) t = t.toUpperCase();
            if (t.length() > 0 && !result.contains(t)) result.add(t);
        }
        return result;
    }
}
