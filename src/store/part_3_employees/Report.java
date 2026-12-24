package store.part_3_employees;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Vector;
import store.common.Sale;

/**
 * Base class of every sales report: the Template Method pattern (lecture 08).
 * <p>
 * {@link #generate()} is the fixed "template": it always builds the report in the same
 * three steps, header, body, footer. It is final, so no subclass can change the order.
 * Each subclass fills in only the step that differs, {@link #body(StringBuilder)}, and
 * gives its title. This is also polymorphism (lecture 07): ReportService holds a
 * Report reference and the right body() runs for each report type.
 * <p>
 * The text is built with StringBuilder (lecture 01). Lines end with "\n";
 * ReportModule turns them into ";" for the protocol.
 * <p>
 * Privacy ASSUMPTION (open question for the lecturer): no report shows employee
 * numbers or customer IDs, only branch, product and category totals.
 */
public abstract class Report {
    /** The sales to report on: a copy from InventoryService, so no lock is needed. */
    protected final Vector<Sale> sales;

    /**
     * @param sales a copy of the sales (InventoryService.getSalesCopy())
     */
    protected Report(Vector<Sale> sales) {
        this.sales = sales;
    }

    /**
     * The template method: builds the whole report in a fixed order.
     *
     * @return the report text, lines separated by "\n"
     */
    public final String generate() {
        StringBuilder sb = new StringBuilder();
        header(sb);
        body(sb);
        footer(sb);
        return sb.toString();
    }

    /** @return the report's title, shown in the header */
    protected abstract String getTitle();

    /**
     * The part that differs between reports: the rows and the totals.
     *
     * @param sb where to write the text
     */
    protected abstract void body(StringBuilder sb);

    /**
     * Step 1: title and creation time. A subclass may override it (a "hook").
     *
     * @param sb where to write the text
     */
    protected void header(StringBuilder sb) {
        line(sb, "==================================================");
        line(sb, "  " + getTitle());
        line(sb, "  Created: " + LocalDateTime.now().withSecond(0).withNano(0));
        line(sb, "==================================================");
    }

    /**
     * Step 3: the closing line. A subclass may override it (a "hook").
     *
     * @param sb where to write the text
     */
    protected void footer(StringBuilder sb) {
        line(sb, "--------------------------------------------------");
        line(sb, "  End of report");
    }

    /** Adds one line of text. */
    protected static void line(StringBuilder sb, String text) {
        sb.append(text).append('\n');
    }

    /**
     * Formats an amount with 2 decimals. Locale.US always uses a dot, never a comma,
     * because a comma would break the protocol (',' separates values).
     */
    protected static String money(double amount) {
        return String.format(Locale.US, "%.2f", amount);
    }

    /** Formats a row of columns, like printf (lecture 01). */
    protected static String row(String format, Object... values) {
        return String.format(Locale.US, format, values);
    }
}
