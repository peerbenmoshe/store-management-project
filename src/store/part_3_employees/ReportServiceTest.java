package store.part_3_employees;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Vector;
import store.common.Branch;
import store.common.Product;
import store.common.Sale;
import store.common.SaleItem;
import store.part_4_inventory.InventoryService;

/**
 * Tests for the four reports. The test builds its own fake sales, whose totals were
 * computed by hand, so it gives the same results with the stubs and with the real
 * InventoryService. It uses only the Team API.
 * <pre>
 *   by branch:   1 Tel Aviv 640.00, 2 Haifa 765.00, 3 Jerusalem 0.00, all 1405.00
 *   by category: Shirts 405.00, Pants 430.00, Coats 570.00
 *   daily:       branch 1 on 2026-12-01: 520.00; branch 2 on 2026-12-02: 510.00
 * </pre>
 * Run: java -cp out store.part_3_employees.ReportServiceTest
 */
public class ReportServiceTest {
    private static int passed = 0;
    private static int failed = 0;

    /** Runs all tests and prints a summary. */
    public static void main(String[] args) throws Exception {
        fillFakeData();

        System.out.println("--- sales by branch ---");
        String branch = byBranch();
        System.out.println(branch);
        check(hasRow(branch, "1 Tel Aviv", "640.00"), "Tel Aviv = 640.00");
        check(hasRow(branch, "2 Haifa", "765.00"), "Haifa = 765.00");
        check(hasRow(branch, "3 Jerusalem", "0.00"), "Jerusalem (no sales) = 0.00");
        check(hasRow(branch, "ALL BRANCHES", "1405.00"), "all branches = 1405.00");

        System.out.println("--- sales by product ---");
        String prod = byProducts(list("SKU-101", "SKU-301", "SKU-999"));
        System.out.println(prod);
        check(hasRow(prod, "SKU-101", "150.00"), "SKU-101 = 150.00");
        check(hasRow(prod, "SKU-301", "570.00"), "SKU-301 = 570.00 (one at 300, one at VIP 270)");
        check(hasRow(prod, "SKU-999", "(unknown product)"), "unknown SKU is shown, not a crash");
        check(hasRow(prod, "TOTAL", "720.00"), "total of chosen = 720.00");
        check(hasRow(byProducts(new Vector<String>()), "TOTAL", "1405.00"), "empty list = all products = 1405.00");

        System.out.println("--- sales by category ---");
        String cat = byCategories(list("shirts", "Pants"));
        System.out.println(cat);
        check(hasRow(cat, "shirts", "405.00"), "Shirts = 405.00 (case ignored)");
        check(hasRow(cat, "Pants", "430.00"), "Pants = 430.00");
        check(hasRow(cat, "TOTAL", "835.00"), "total = 835.00");
        String all = byCategories(new Vector<String>());
        check(hasRow(all, "Coats", "570.00") && hasRow(all, "TOTAL", "1405.00"), "empty list = all categories = 1405.00");

        System.out.println("--- daily ---");
        String d1 = daily(1, LocalDate.parse("2026-12-01"));
        System.out.println(d1);
        check(d1.contains("Sales: 2") && d1.contains("Total: 520.00"), "branch 1 on 2026-12-01: 2 sales, 520.00");
        check(hasRow(d1, "SKU-101 White T-shirt", "100.00") && hasRow(d1, "SKU-301 Winter coat", "300.00"),
                "daily by product: T-shirt 100.00, coat 300.00");
        check(hasRow(d1, "Shirts", "100.00") && hasRow(d1, "Pants", "120.00") && hasRow(d1, "Coats", "300.00"),
                "daily by category: Shirts 100.00, Pants 120.00, Coats 300.00");
        String d2 = daily(2, LocalDate.parse("2026-12-02"));
        check(d2.contains("Sales: 2") && d2.contains("Total: 510.00"), "branch 2 on 2026-12-02: 2 sales, 510.00");
        String d3 = daily(3, LocalDate.parse("2026-12-01"));
        check(d3.contains("No sales on this day.") && d3.contains("Total: 0.00"), "branch 3: no sales");

        System.out.println("--- through ReportService ---");
        InventoryService.getInstance().load();
        ReportService service = ReportService.getInstance();
        check(service.salesByBranch().contains("ALL BRANCHES"), "ReportService.salesByBranch works");
        check(hasRow(service.salesByProducts(list(" no-such-sku ")), "NO-SUCH-SKU", "(unknown product)"),
                "ReportService trims and upper-cases SKUs");
        check(service.salesByCategories(null).contains("TOTAL"), "ReportService: null = all categories");
        check(service.dailyReport(1, LocalDate.parse("1999-01-01")).contains("No sales on this day."),
                "ReportService.dailyReport works");

        System.out.println("--- privacy and protocol safety ---");
        String everything = branch + prod + cat + d1 + d2;
        check(!everything.contains("318765432") && !everything.contains("1001"),
                "no customer ID or employee number in any report");
        check(everything.indexOf('|') < 0 && everything.indexOf(';') < 0, "no '|' or ';' in report text");

        testThreads();

        System.out.println();
        System.out.println("ReportServiceTest: " + passed + " passed, " + failed + " failed");
    }

    /** Lecture 09: 8 threads build reports at the same time; all must get the same totals. */
    private static void testThreads() throws Exception {
        System.out.println("--- threads ---");
        final int[] bad = new int[1];
        Thread[] threads = new Thread[8];
        for (int t = 0; t < threads.length; t++) {
            threads[t] = new Thread(new Runnable() {
                public void run() {
                    for (int i = 0; i < 50; i++) {
                        String s = byBranch();
                        if (!hasRow(s, "ALL BRANCHES", "1405.00")) {
                            synchronized (bad) { bad[0]++; }
                        }
                    }
                }
            });
            threads[t].start();
        }
        for (Thread t : threads) t.join();
        check(bad[0] == 0, "400 reports from 8 threads, all with total 1405.00");
    }

    // ------------------------------------------------- fake data and short helpers

    private static final Vector<Branch> branches = new Vector<Branch>();
    private static final Vector<Product> products = new Vector<Product>();
    private static final Vector<Sale> sales = new Vector<Sale>();

    private static void fillFakeData() {
        branches.add(new Branch(1, "Tel Aviv"));
        branches.add(new Branch(2, "Haifa"));
        branches.add(new Branch(3, "Jerusalem"));
        Product tshirt = new Product("SKU-101", "White T-shirt", "Shirts", 50);
        Product shirt = new Product("SKU-102", "Blue shirt", "Shirts", 85);
        Product jeans = new Product("SKU-201", "Black jeans", "Pants", 120);
        Product shorts = new Product("SKU-202", "Shorts", "Pants", 70);
        Product coat = new Product("SKU-301", "Winter coat", "Coats", 300);
        products.add(tshirt);
        products.add(shirt);
        products.add(jeans);
        products.add(shorts);
        products.add(coat);
        addSale(1, "2026-12-01T10:15", 1, new SaleItem(tshirt, 2, 50), new SaleItem(jeans, 1, 120));  // 220
        addSale(2, "2026-12-01T12:30", 1, new SaleItem(coat, 1, 300));                                // 300
        addSale(3, "2026-12-01T16:45", 2, new SaleItem(shirt, 3, 85));                                // 255
        addSale(4, "2026-12-02T09:05", 1, new SaleItem(shorts, 1, 70), new SaleItem(tshirt, 1, 50));  // 120
        addSale(5, "2026-12-02T11:20", 2, new SaleItem(jeans, 2, 120));                               // 240
        addSale(6, "2026-12-02T14:00", 2, new SaleItem(coat, 1, 270));                                // 270, VIP price
    }

    private static void addSale(int id, String time, int branchId, SaleItem... items) {
        Vector<SaleItem> v = new Vector<SaleItem>();
        for (SaleItem item : items) v.add(item);
        sales.add(new Sale(id, LocalDateTime.parse(time), branchId, 1001, "318765432", v));
    }

    private static String byBranch() {
        return new SalesByBranchReport(sales, branches).generate();
    }

    private static String byProducts(Vector<String> skus) {
        return new SalesByProductsReport(sales, products, skus).generate();
    }

    private static String byCategories(Vector<String> categories) {
        return new SalesByCategoriesReport(sales, products, categories).generate();
    }

    private static String daily(int branchId, LocalDate date) {
        String name = "";
        for (Branch b : branches) {
            if (b.getId() == branchId) name = b.getName();
        }
        return new DailyReport(sales, branchId, name, date).generate();
    }

    /** @return true if some line starts with first and contains value */
    private static boolean hasRow(String report, String first, String value) {
        for (String line : report.split("\n")) {
            if (line.trim().startsWith(first) && line.contains(value)) return true;
        }
        return false;
    }

    private static Vector<String> list(String... values) {
        Vector<String> v = new Vector<String>();
        for (String s : values) v.add(s);
        return v;
    }

    private static void check(boolean ok, String what) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "PASS  " : "FAIL  ") + what);
    }
}
