package store.part_5_customers;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Vector;

import store.common.Customer;
import store.common.InvalidInputException;
import store.common.NotFoundException;

/**
 * Small test for CustomerService and CustomerFactory, run before the network is connected:
 * {@code java -cp out store.part_5_customers.CustomerServiceTest}
 * <p>
 * Uses its own file, customers-test.txt, so data/customers.txt is never touched, and
 * deletes it at the end. Prints PASS or FAIL for each check and the number of failures.
 */
public class CustomerServiceTest {
    private static final String TEST_FILE = "customers-test.txt";
    private static int failures = 0;

    /**
     * Runs all checks.
     *
     * @param args not used
     * @throws Exception if a step that should work throws
     */
    public static void main(String[] args) throws Exception {
        new File(TEST_FILE).delete();            // start clean
        CustomerService service = new CustomerService(TEST_FILE);
        service.load();
        check(service.getAll().size() == 0, "missing file loads as empty");

        // Polymorphism: the same price gives a different result per type.
        service.add(CustomerFactory.create("NEW", "111111111", "Dana Levi", "0501111111"));
        service.add(CustomerFactory.create("returning", "222222222", "Avi Cohen", "0502222222"));
        service.add(CustomerFactory.create(" VIP ", "333333333", "Noa Mizrahi", "0503333333"));
        check(service.getAll().size() == 3, "3 customers added");
        check(service.findById("111111111").calculatePrice(100) == 95, "NEW pays 95 of 100");
        check(service.findById("222222222").calculatePrice(100) == 90, "RETURNING pays 90 of 100");
        check(service.findById("333333333").calculatePrice(100) == 85, "VIP pays 85 of 100");

        expectInvalid(service, "NEW", "111111111", "Someone Else", "0509999999", "duplicate ID rejected");
        expectInvalid(service, "GOLD", "444444444", "Ron Shapira", "0504444444", "unknown type rejected");
        expectInvalid(service, "NEW", "12345", "Ron Shapira", "0504444444", "short ID rejected");
        expectInvalid(service, "NEW", "444444444", "Ron, Shapira", "0504444444", "comma in name rejected");
        expectInvalid(service, "NEW", "444444444", "Ron Shapira", "05-444", "bad phone rejected");

        // Changing the type replaces the object with another subclass.
        service.update(CustomerFactory.create("VIP", "222222222", "Avi Cohen", "0502222222"));
        check(service.findById("222222222").getType().equals("VIP"), "update changed type to VIP");
        try {
            service.update(CustomerFactory.create("NEW", "999999999", "Nobody Here", "0500000000"));
            check(false, "update of unknown ID throws NotFoundException");
        } catch (NotFoundException e) {
            check(true, "update of unknown ID throws NotFoundException: " + e.getMessage());
        }

        // A purchase moves NEW to RETURNING; VIP stays VIP.
        service.recordPurchase("111111111", 50);
        check(service.findById("111111111").getType().equals("RETURNING"), "NEW became RETURNING after a purchase");
        service.recordPurchase("333333333", 50);
        check(service.findById("333333333").getType().equals("VIP"), "VIP stays VIP after a purchase");

        // Save and load: a new service on the same file sees the same customers.
        CustomerService reloaded = new CustomerService(TEST_FILE);
        reloaded.load();
        check(reloaded.getAll().size() == 3, "reload finds 3 customers");
        check(reloaded.findById("222222222").getType().equals("VIP"), "reload keeps the VIP type");

        // Two threads add the same new ID at the same time: exactly one may succeed.
        final CustomerService shared = service;
        final Vector<String> results = new Vector<String>();     // Vector is synchronized
        Thread[] threads = new Thread[2];
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(new Runnable() {
                public void run() {
                    try {
                        shared.add(CustomerFactory.create("NEW", "555555555", "Tamar Ben David", "0505555555"));
                        results.add("added");
                    } catch (InvalidInputException e) {
                        results.add("rejected");
                    }
                }
            });
            threads[i].start();
        }
        for (int i = 0; i < threads.length; i++) {
            threads[i].join();
        }
        check(results.contains("added") && results.contains("rejected"),
                "same ID from two threads: one added, one rejected " + results);

        // A file with bad lines: they are skipped and the good ones load.
        PrintWriter pw = new PrintWriter(new File(TEST_FILE));
        pw.println("111111111,Dana Levi,0501111111,NEW");
        pw.println("this line is broken");
        pw.println("222222222,Avi Cohen,0502222222,GOLD");
        pw.println("111111111,Dana Again,0501111111,VIP");
        pw.close();
        CustomerService withBadLines = new CustomerService(TEST_FILE);
        withBadLines.load();
        check(withBadLines.getAll().size() == 1, "bad and duplicate lines skipped, 1 customer loaded");

        new File(TEST_FILE).delete();
        Logger.getInstance().shutdown();          // let the log writer thread end
        System.out.println(failures == 0 ? "ALL PASSED" : failures + " FAILED");
    }

    /** Expects create + add to be rejected with InvalidInputException. */
    private static void expectInvalid(CustomerService service, String type, String id,
                                      String name, String phone, String what) {
        try {
            service.add(CustomerFactory.create(type, id, name, phone));
            check(false, what);
        } catch (InvalidInputException e) {
            check(true, what + ": " + e.getMessage());
        }
    }

    /** Prints PASS or FAIL for one check. */
    private static void check(boolean ok, String what) {
        if (!ok) {
            failures++;
        }
        System.out.println((ok ? "PASS " : "FAIL ") + what);
    }
}
