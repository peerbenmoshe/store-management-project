package store.part_3_employees;

import java.util.HashMap;
import java.util.Vector;
import store.common.Branch;
import store.common.Sale;

/**
 * Report: total sales of every branch (requirement 7, "sales by branch").
 * Sums with a HashMap from branch id to total (lecture 05).
 */
public class SalesByBranchReport extends Report {
    private final Vector<Branch> branches;

    /**
     * @param sales    a copy of all sales
     * @param branches all branches, so a branch with no sales still shows 0.00
     */
    public SalesByBranchReport(Vector<Sale> sales, Vector<Branch> branches) {
        super(sales);
        this.branches = branches;
    }

    /** {@inheritDoc} */
    @Override
    protected String getTitle() {
        return "Sales by branch";
    }

    /** One row per branch: number of sales and total amount, then the chain total. */
    @Override
    protected void body(StringBuilder sb) {
        HashMap<Integer, Double> totals = new HashMap<Integer, Double>();
        HashMap<Integer, Integer> counts = new HashMap<Integer, Integer>();
        for (Sale sale : sales) {
            int b = sale.getBranchId();
            totals.put(b, totals.getOrDefault(b, 0.0) + sale.getTotal());
            counts.put(b, counts.getOrDefault(b, 0) + 1);
        }

        line(sb, row("%-25s %8s %14s", "Branch", "Sales", "Total"));
        double grandTotal = 0;
        int grandCount = 0;
        Vector<Integer> shown = new Vector<Integer>();
        for (Branch branch : branches) {
            int id = branch.getId();
            double total = totals.getOrDefault(id, 0.0);
            int count = counts.getOrDefault(id, 0);
            line(sb, row("%-25s %8d %14s", id + " " + branch.getName(), count, money(total)));
            grandTotal += total;
            grandCount += count;
            shown.add(id);
        }
        // Sales of a branch that is not in the branch list (should not happen) are not lost.
        for (Integer id : totals.keySet()) {
            if (!shown.contains(id)) {
                line(sb, row("%-25s %8d %14s", id + " (unknown branch)", counts.get(id), money(totals.get(id))));
                grandTotal += totals.get(id);
                grandCount += counts.get(id);
            }
        }
        line(sb, row("%-25s %8d %14s", "ALL BRANCHES", grandCount, money(grandTotal)));
    }
}
