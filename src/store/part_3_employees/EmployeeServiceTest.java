package store.part_3_employees;

import java.io.File;
import java.io.PrintWriter;
import java.util.Scanner;
import java.util.Vector;
import store.common.Employee;
import store.common.InvalidInputException;
import store.common.NotFoundException;
import store.common.Role;
import store.part_4_inventory.InventoryService;

/**
 * Tests for EmployeeService with a small main (no JUnit, as in the course).
 * Uses its own file test-data/employees-test.txt, never the real data.
 * Run: java -cp out store.part_3_employees.EmployeeServiceTest
 */
public class EmployeeServiceTest {
    private static int passed = 0;
    private static int failed = 0;
    private static final String FILE = "test-data/employees-test.txt";

    /** Runs all tests and prints a summary. */
    public static void main(String[] args) throws Exception {
        InventoryService.getInstance().load();     // branches 1 to 3 must exist
        writeSeedFile();
        EmployeeService.setFileName(FILE);
        EmployeeService service = EmployeeService.getInstance();
        service.load();

        testLoadAndFind(service);
        testValidation(service);
        testAddUpdateRemove(service);
        testSaveAndReload(service);
        testThreads(service);

        System.out.println();
        System.out.println("EmployeeServiceTest: " + passed + " passed, " + failed + " failed");
    }

    /** The seed file has 3 employees, one of them on a bad line that must be skipped. */
    private static void testLoadAndFind(EmployeeService s) throws Exception {
        System.out.println("--- load and find ---");
        check(s.getByBranch(1).size() == 2, "branch 1 has 2 employees");
        check(s.getByBranch(2).size() == 1, "branch 2 has 1 employee");
        check(s.findByNumber(1001).getFullName().equals("Noa Levi"), "findByNumber(1001) is Noa Levi");
        try {
            s.findByNumber(9999);
            check(false, "findByNumber(9999) should throw");
        } catch (NotFoundException e) {
            check(true, "findByNumber(9999) throws NotFoundException: " + e.getMessage());
        }
    }

    /** Every invalid field must be rejected with InvalidInputException. */
    private static void testValidation(EmployeeService s) {
        System.out.println("--- validation ---");
        expectInvalid(s, emp("12345678", "Short Id", "0501234567", "1234", 1, 5001), "ID with 8 digits");
        expectInvalid(s, emp("12345678a", "Letter Id", "0501234567", "1234", 1, 5001), "ID with a letter");
        expectInvalid(s, emp("111111118", "Short Phone", "050123456", "1234", 1, 5001), "phone with 9 digits");
        expectInvalid(s, emp("111111118", "Bad Bank", "0501234567", "12", 1, 5001), "bank account with 2 digits");
        expectInvalid(s, emp("111111118", "No Branch", "0501234567", "1234", 99, 5001), "branch 99 does not exist");
        expectInvalid(s, emp("111111118", "X", "0501234567", "1234", 1, 5001), "name too short");
        expectInvalid(s, emp("111111118", "Same Number", "0501234567", "1234", 1, 1001), "employee number already used");
        expectInvalid(s, emp("123456782", "Same Id", "0501234567", "1234", 1, 5001), "ID already used");
        expectInvalid(s, emp("111111118", "Zero Number", "0501234567", "1234", 1, 0), "employee number 0");
    }

    /** The normal flow: add, update, remove. */
    private static void testAddUpdateRemove(EmployeeService s) throws Exception {
        System.out.println("--- add, update, remove ---");
        s.add(emp("111111118", "New Person", "0501234567", "5555", 1, 5001));
        check(s.findByNumber(5001).getFullName().equals("New Person"), "added 5001");

        s.update(new Employee("111111118", "New Person", "0509999999", "5555", 2, 5001, Role.SHIFT_MANAGER));
        Employee e = s.findByNumber(5001);
        check(e.getPhone().equals("0509999999") && e.getBranchId() == 2 && e.getRole() == Role.SHIFT_MANAGER,
                "updated phone, branch and role of 5001");

        try {
            s.update(new Employee("123456782", "Steals Id", "0501234567", "5555", 2, 5001, Role.SELLER));
            check(false, "update to another employee's ID should throw");
        } catch (InvalidInputException ex) {
            check(true, "update to another employee's ID is rejected");
        }
        try {
            s.update(emp("222222226", "Ghost", "0501234567", "5555", 1, 7777));
            check(false, "update of a missing number should throw");
        } catch (NotFoundException ex) {
            check(true, "update of a missing number throws NotFoundException");
        }

        s.remove(5001);
        try {
            s.findByNumber(5001);
            check(false, "5001 should be gone");
        } catch (NotFoundException ex) {
            check(true, "removed 5001");
        }
        try {
            s.remove(5001);
            check(false, "removing twice should throw");
        } catch (NotFoundException ex) {
            check(true, "removing twice throws NotFoundException");
        }
    }

    /** After a change the file must hold exactly the employees in memory. */
    private static void testSaveAndReload(EmployeeService s) throws Exception {
        System.out.println("--- save and reload ---");
        s.add(emp("333333334", "Saved Person", "0501234567", "5555", 3, 6001));
        int lines = countLines();
        check(lines == 4, "file has 4 lines after add (3 good seed + 1), got " + lines);
        s.load();                                       // read the file again
        check(s.findByNumber(6001).getFullName().equals("Saved Person"), "6001 is back after reload");
        s.remove(6001);
    }

    /**
     * Lecture 09: 10 threads add 20 employees each at the same time, while another
     * thread keeps reading. With synchronized, no add is lost and nothing crashes.
     */
    private static void testThreads(final EmployeeService s) throws Exception {
        System.out.println("--- threads ---");
        final int threads = 10;
        final int perThread = 20;
        final int before = s.getByBranch(1).size();
        final int[] errors = new int[1];
        Thread[] workers = new Thread[threads];

        for (int t = 0; t < threads; t++) {
            final int base = 100000 + t * 1000;
            workers[t] = new Thread(new Runnable() {          // anonymous class, lecture 09
                public void run() {
                    for (int i = 0; i < perThread; i++) {
                        int number = base + i;
                        String id = String.valueOf(100000000 + number);   // 9 digits, unique
                        try {
                            s.add(new Employee(id, "Thread Worker", "0501234567", "5555", 1, number, Role.SELLER));
                        } catch (InvalidInputException e) {
                            synchronized (errors) { errors[0]++; }
                        }
                    }
                }
            });
        }
        Thread reader = new Thread(new Runnable() {
            public void run() {
                for (int i = 0; i < 200; i++) {
                    for (Employee e : s.getByBranch(1)) {   // a copy: safe to loop
                        e.getFullName();
                    }
                }
            }
        });

        for (Thread w : workers) w.start();
        reader.start();
        for (Thread w : workers) w.join();                  // wait for all (lecture 09)
        reader.join();

        int after = s.getByBranch(1).size();
        check(errors[0] == 0, "no add failed (" + errors[0] + " errors)");
        check(after == before + threads * perThread,
                "branch 1 grew by exactly " + threads * perThread + " (" + before + " -> " + after + ")");
        check(countLines() == s.getByBranch(1).size() + s.getByBranch(2).size() + s.getByBranch(3).size(),
                "file lines match the list");

        // A second thread trying the SAME number: exactly one must win.
        final int[] wins = new int[1];
        Thread[] racers = new Thread[5];
        for (int t = 0; t < racers.length; t++) {
            final String id = String.valueOf(444444440 + t);
            racers[t] = new Thread(new Runnable() {
                public void run() {
                    try {
                        s.add(new Employee(id, "Racer", "0501234567", "5555", 2, 8888, Role.CASHIER));
                        synchronized (wins) { wins[0]++; }
                    } catch (InvalidInputException e) {
                        // expected for all but one
                    }
                }
            });
        }
        for (Thread r : racers) r.start();
        for (Thread r : racers) r.join();
        check(wins[0] == 1, "5 threads add number 8888 at once, exactly 1 succeeds (" + wins[0] + ")");
    }

    // ---------------------------------------------------------------- helpers

    private static Employee emp(String id, String name, String phone, String bank, int branch, int number) {
        return new Employee(id, name, phone, bank, branch, number, Role.CASHIER);
    }

    private static void expectInvalid(EmployeeService s, Employee e, String what) {
        try {
            s.add(e);
            check(false, what + " should be rejected");
        } catch (InvalidInputException ex) {
            check(true, what + " rejected: " + ex.getMessage());
        }
    }

    private static void check(boolean ok, String what) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "PASS  " : "FAIL  ") + what);
    }

    private static void writeSeedFile() throws Exception {
        new File("test-data").mkdirs();
        PrintWriter pw = new PrintWriter(new File(FILE));
        pw.println("123456782,Noa Levi,0521111111,10012345,1,1001,SHIFT_MANAGER");
        pw.println("234567891,Yossi Cohen,0522222222,10023456,1,1002,CASHIER");
        pw.println("this line is broken");
        pw.println("456789123,Dan Mizrahi,0524444444,20012345,2,2001,SHIFT_MANAGER");
        pw.close();
    }

    private static int countLines() throws Exception {
        Scanner sc = new Scanner(new File(FILE));
        int n = 0;
        while (sc.hasNextLine()) { sc.nextLine(); n++; }
        sc.close();
        return n;
    }
}
