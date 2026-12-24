package store.part_3_employees;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Vector;
import store.common.Sale;
import store.common.SaleItem;

/**
 * Report: every sale of one branch on one day, then the day's totals by product and by
 * category (the spec asks for a daily report by branch, product or category).
 * Uses LocalDate (lecture 06) and sums with HashMap (lecture 05).
 * ASSUMPTION (open question for the lecturer): one day only, no date ranges.
 */
public class DailyReport extends Report {
    private final int branchId;
    private final String branchName;
    private final LocalDate date;

    /**
     * @param sales      a copy of all sales
     * @param branchId   the branch
     * @param branchName the branch name for the title
     * @param date       the day
     */
    public DailyReport(Vector<Sale> sales, int branchId, String branchName, LocalDate date) {
        super(sales);
        this.branchId = branchId;
        this.branchName = branchName;
        this.date = date;
    }

    /** {@inheritDoc} */
    @Override
    protected String getTitle() {
        return "Daily report - branch " + branchId + " " + branchName + " - " + date;
    }

    /** Each sale of the day with its lines, the totals by product and category, then the day's totals. */
    @Override
    protected void body(StringBuilder sb) {
        int count = 0;
        int units = 0;
        double total = 0;
        // The Vectors keep the names in the order they were first sold; the maps hold the sums.
        Vector<String> products = new Vector<String>();
        HashMap<String, Integer> productUnits = new HashMap<String, Integer>();
        HashMap<String, Double> productTotals = new HashMap<String, Double>();
        Vector<String> categories = new Vector<String>();
        HashMap<String, Integer> categoryUnits = new HashMap<String, Integer>();
        HashMap<String, Double> categoryTotals = new HashMap<String, Double>();

        for (Sale sale : sales) {
            if (sale.getBranchId() != branchId) continue;
            if (!sale.getTime().toLocalDate().equals(date)) continue;
            count++;
            line(sb, row("Sale #%d at %s  total %s", sale.getSaleId(),
                    sale.getTime().toLocalTime(), money(sale.getTotal())));
            for (SaleItem item : sale.getItems()) {
                line(sb, row("    %d x %-20s @ %10s = %10s", item.getQuantity(),
                        item.getProduct().getName(), money(item.getUnitPrice()), money(item.getTotal())));
                units += item.getQuantity();
                String product = item.getProduct().getSku() + " " + item.getProduct().getName();
                addTo(products, productUnits, productTotals, product, item);
                addTo(categories, categoryUnits, categoryTotals, item.getProduct().getCategory(), item);
            }
            total += sale.getTotal();
        }
        if (count == 0) {
            line(sb, "No sales on this day.");
        } else {
            totalsTable(sb, "By product", products, productUnits, productTotals);
            totalsTable(sb, "By category", categories, categoryUnits, categoryTotals);
        }
        line(sb, "");
        line(sb, row("Sales: %d   Units: %d   Total: %s", count, units, money(total)));
    }

    /** Adds one sale line to the sums of the given name (a product or a category). */
    private static void addTo(Vector<String> names, HashMap<String, Integer> units,
                              HashMap<String, Double> totals, String name, SaleItem item) {
        if (!names.contains(name)) names.add(name);
        units.put(name, units.getOrDefault(name, 0) + item.getQuantity());
        totals.put(name, totals.getOrDefault(name, 0.0) + item.getTotal());
    }

    /** Writes a small table: one row per name with its units and total. */
    private static void totalsTable(StringBuilder sb, String title, Vector<String> names,
                                    HashMap<String, Integer> units, HashMap<String, Double> totals) {
        line(sb, "");
        line(sb, row("%-30s %6s %14s", title, "Units", "Total"));
        for (String name : names) {
            line(sb, row("%-30s %6d %14s", name, units.get(name), money(totals.get(name))));
        }
    }
}
