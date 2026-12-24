package store.part_3_employees;

import java.util.HashMap;
import java.util.Vector;
import store.common.Product;
import store.common.Sale;
import store.common.SaleItem;

/**
 * Report: units sold and total amount for chosen products (requirement 7).
 * ASSUMPTION: an empty list of SKUs means "all products".
 */
public class SalesByProductsReport extends Report {
    private final Vector<Product> products;
    private final Vector<String> skus;

    /**
     * @param sales    a copy of all sales
     * @param products all products, to show names and to list "all products"
     * @param skus     the chosen SKUs (upper case, trimmed); empty means all products
     */
    public SalesByProductsReport(Vector<Sale> sales, Vector<Product> products, Vector<String> skus) {
        super(sales);
        this.products = products;
        this.skus = skus;
    }

    /** {@inheritDoc} */
    @Override
    protected String getTitle() {
        return "Sales by product";
    }

    /** One row per chosen product (units and total), then the total of all chosen products. */
    @Override
    protected void body(StringBuilder sb) {
        HashMap<String, Product> bySku = new HashMap<String, Product>();
        for (Product p : products) bySku.put(p.getSku().toUpperCase(), p);

        Vector<String> chosen = new Vector<String>();
        if (skus.isEmpty()) {
            for (Product p : products) chosen.add(p.getSku().toUpperCase());
        } else {
            chosen.addAll(skus);
        }

        HashMap<String, Integer> units = new HashMap<String, Integer>();
        HashMap<String, Double> totals = new HashMap<String, Double>();
        for (Sale sale : sales) {
            for (SaleItem item : sale.getItems()) {
                String sku = item.getProduct().getSku().toUpperCase();
                units.put(sku, units.getOrDefault(sku, 0) + item.getQuantity());
                totals.put(sku, totals.getOrDefault(sku, 0.0) + item.getTotal());
            }
        }

        line(sb, row("%-10s %-20s %6s %14s", "SKU", "Product", "Units", "Total"));
        int allUnits = 0;
        double allTotal = 0;
        for (String sku : chosen) {
            Product p = bySku.get(sku);
            String name = (p == null) ? "(unknown product)" : p.getName();
            int u = units.getOrDefault(sku, 0);
            double t = totals.getOrDefault(sku, 0.0);
            line(sb, row("%-10s %-20s %6d %14s", sku, name, u, money(t)));
            allUnits += u;
            allTotal += t;
        }
        line(sb, row("%-10s %-20s %6d %14s", "TOTAL", "", allUnits, money(allTotal)));
    }
}
