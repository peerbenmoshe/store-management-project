package store.part_3_employees;

import java.util.HashMap;
import java.util.Vector;
import store.common.Product;
import store.common.Sale;
import store.common.SaleItem;

/**
 * Report: units sold and total amount for chosen categories (requirement 7).
 * Categories are matched without regard to upper/lower case ("shirts" = "Shirts").
 * ASSUMPTION: an empty list of categories means "all categories".
 */
public class SalesByCategoriesReport extends Report {
    private final Vector<Product> products;
    private final Vector<String> categories;

    /**
     * @param sales      a copy of all sales
     * @param products   all products, to list "all categories"
     * @param categories the chosen categories; empty means all
     */
    public SalesByCategoriesReport(Vector<Sale> sales, Vector<Product> products, Vector<String> categories) {
        super(sales);
        this.products = products;
        this.categories = categories;
    }

    /** {@inheritDoc} */
    @Override
    protected String getTitle() {
        return "Sales by category";
    }

    /** One row per chosen category, then the total. Sums with a HashMap (lecture 05). */
    @Override
    protected void body(StringBuilder sb) {
        Vector<String> chosen = new Vector<String>();
        if (categories.isEmpty()) {
            for (Product p : products) {
                if (!containsIgnoreCase(chosen, p.getCategory())) chosen.add(p.getCategory());
            }
        } else {
            for (String c : categories) {
                if (!containsIgnoreCase(chosen, c)) chosen.add(c);
            }
        }

        // Key: the category in lower case, so the match ignores case.
        HashMap<String, Integer> units = new HashMap<String, Integer>();
        HashMap<String, Double> totals = new HashMap<String, Double>();
        for (Sale sale : sales) {
            for (SaleItem item : sale.getItems()) {
                String cat = item.getProduct().getCategory().toLowerCase();
                units.put(cat, units.getOrDefault(cat, 0) + item.getQuantity());
                totals.put(cat, totals.getOrDefault(cat, 0.0) + item.getTotal());
            }
        }

        line(sb, row("%-20s %6s %14s", "Category", "Units", "Total"));
        int allUnits = 0;
        double allTotal = 0;
        for (String c : chosen) {
            String key = c.toLowerCase();
            int u = units.getOrDefault(key, 0);
            double t = totals.getOrDefault(key, 0.0);
            line(sb, row("%-20s %6d %14s", c, u, money(t)));
            allUnits += u;
            allTotal += t;
        }
        line(sb, row("%-20s %6d %14s", "TOTAL", allUnits, money(allTotal)));
    }

    /** @return true if list has text, ignoring case */
    private static boolean containsIgnoreCase(Vector<String> list, String text) {
        for (String s : list) {
            if (s.equalsIgnoreCase(text)) return true;
        }
        return false;
    }
}
