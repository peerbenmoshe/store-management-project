package store.part_3_employees;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Scanner;
import java.util.Vector;
import store.common.Branch;
import store.common.Employee;
import store.common.InvalidInputException;
import store.common.LogType;
import store.common.NotFoundException;
import store.part_5_customers.Logger;
import store.part_4_inventory.InventoryService;
import store.part_1_server.Persistable;

/**
 * Manages all the employees of the chain (requirement 8): add, edit, remove, list by
 * branch and find by number. The data is kept in a Vector (lecture 05) and saved to
 * data/employees.txt with PrintWriter, read back with Scanner (lecture 04).
 * <p>
 * Singleton (lecture 08): the whole server shares one list.
 * Thread safety (lecture 09): many client threads call this service at once, so every
 * public method that touches the list is synchronized on this object. A check and the
 * change after it ("is the number free?" then "add") therefore happen as one step.
 * <p>
 * Owner: TeamMember#3. Public methods are fixed by the Team API.
 */
public class EmployeeService implements Persistable {
    /** The file this service owns (Team API, "Data files"). */
    private static String fileName = "data/employees.txt";

    private static EmployeeService instance;

    /** All employees. Used only inside synchronized methods. */
    private final Vector<Employee> employees = new Vector<Employee>();

    private EmployeeService() { }

    /** @return the single EmployeeService (Singleton, lecture 08) */
    public static synchronized EmployeeService getInstance() {
        if (instance == null) instance = new EmployeeService();
        return instance;
    }

    /**
     * TEST HOOK (not in the Team API, package-private): lets the tests use their own
     * file so they never touch the real data. Call before load().
     *
     * @param name the path of the file to use
     */
    static void setFileName(String name) {
        fileName = name;
    }

    // ---------------------------------------------------------------- Team API

    /**
     * Finds an employee by number. TeamMember#2's login uses it.
     *
     * @param employeeNumber the employee number
     * @return the employee (immutable, safe to share)
     * @throws NotFoundException if no employee has this number
     */
    public synchronized Employee findByNumber(int employeeNumber) throws NotFoundException {
        Employee e = findOrNull(employeeNumber);
        if (e == null) {
            throw new NotFoundException("No employee with number " + employeeNumber + ".");
        }
        return e;
    }

    /**
     * Lists the employees of one branch.
     *
     * @param branchId the branch
     * @return a new Vector (a copy), so the caller can loop over it with no lock
     */
    public synchronized Vector<Employee> getByBranch(int branchId) {
        Vector<Employee> result = new Vector<Employee>();
        for (Employee e : employees) {
            if (e.getBranchId() == branchId) result.add(e);
        }
        return result;
    }

    /**
     * Adds a new employee and saves the file.
     *
     * @param e the new employee
     * @throws InvalidInputException if a field is not valid, or the ID or the
     *                               employee number is already used
     */
    public synchronized void add(Employee e) throws InvalidInputException {
        validate(e);
        if (findOrNull(e.getEmployeeNumber()) != null) {
            throw new InvalidInputException("Employee number " + e.getEmployeeNumber() + " is already used.");
        }
        if (employees.contains(e)) {           // equals compares the ID (lecture 05)
            throw new InvalidInputException("An employee with ID " + e.getId() + " already exists.");
        }
        employees.add(e);
        save();
        Logger.getInstance().log(LogType.EMPLOYEE, "Employee added: " + e.getEmployeeNumber()
                + " " + e.getFullName() + ", branch " + e.getBranchId() + ", " + e.getRole());
    }

    /**
     * Replaces the employee that has the same employee number with e, and saves the file.
     * The employee number is the key and cannot change; every other field can.
     *
     * @param e the new details
     * @throws NotFoundException     if no employee has e's number
     * @throws InvalidInputException if a field is not valid, or the new ID belongs to
     *                               another employee
     */
    public synchronized void update(Employee e) throws NotFoundException, InvalidInputException {
        validate(e);
        Employee old = findByNumber(e.getEmployeeNumber());
        for (Employee other : employees) {
            if (other != old && other.getId().equals(e.getId())) {
                throw new InvalidInputException("ID " + e.getId() + " belongs to another employee.");
            }
        }
        employees.set(employees.indexOf(old), e);
        save();
        Logger.getInstance().log(LogType.EMPLOYEE, "Employee updated: " + e.getEmployeeNumber()
                + " " + e.getFullName() + ", branch " + e.getBranchId() + ", " + e.getRole());
    }

    /**
     * Removes an employee and saves the file.
     *
     * @param employeeNumber the employee to remove
     * @throws NotFoundException if no employee has this number
     */
    public synchronized void remove(int employeeNumber) throws NotFoundException {
        Employee e = findByNumber(employeeNumber);
        employees.remove(e);
        save();
        Logger.getInstance().log(LogType.EMPLOYEE, "Employee removed: " + employeeNumber
                + " " + e.getFullName());
    }

    /**
     * Reads data/employees.txt (lecture 04). Called once on server start.
     * A missing file means "no employees yet". A bad line is reported and skipped,
     * so one typo does not stop the server.
     */
    public synchronized void load() {
        employees.clear();
        File file = new File(fileName);
        if (!file.exists()) {
            System.err.println("EmployeeService: " + fileName + " not found, starting with no employees.");
            return;
        }
        Scanner s = null;
        try {
            s = new Scanner(file);
            while (s.hasNextLine()) {
                try {
                    Employee e = new Employee(s);           // reads one line
                    if (findOrNull(e.getEmployeeNumber()) == null && !employees.contains(e)) {
                        employees.add(e);
                    } else {
                        System.err.println("EmployeeService: duplicate employee skipped: " + e);
                    }
                } catch (InvalidInputException ex) {
                    System.err.println("EmployeeService: " + ex.getMessage());
                }
            }
        } catch (FileNotFoundException ex) {
            System.err.println(ex);
        } finally {
            if (s != null) s.close();                       // lecture 03: finally closes
        }
    }

    /**
     * Writes all employees to data/employees.txt, one per line (lecture 04).
     * Called after every change and on shutdown. Never throws: an error is printed.
     */
    public synchronized void save() {
        PrintWriter pw = null;
        try {
            File file = new File(fileName);
            if (file.getParentFile() != null) file.getParentFile().mkdirs();
            pw = new PrintWriter(file);
            for (Employee e : employees) {
                e.save(pw);
            }
        } catch (FileNotFoundException ex) {
            System.err.println("EmployeeService: cannot save " + fileName + ": " + ex.getMessage());
        } finally {
            if (pw != null) pw.close();                     // data is written only after close
        }
    }

    // ---------------------------------------------------------------- private helpers

    /** @return the employee with this number, or null. Caller holds the lock. */
    private Employee findOrNull(int employeeNumber) {
        for (Employee e : employees) {
            if (e.getEmployeeNumber() == employeeNumber) return e;
        }
        return null;
    }

    /**
     * Checks every field of an employee (team plan, Part 3 step 2).
     *
     * @throws InvalidInputException with a readable sentence for the first bad field
     */
    private void validate(Employee e) throws InvalidInputException {
        if (e == null) throw new InvalidInputException("Employee details are missing.");
        if (!isDigits(e.getId(), 9, 9)) {
            throw new InvalidInputException("ID must be exactly 9 digits.");
        }
        if (e.getFullName() == null || e.getFullName().trim().length() < 2) {
            throw new InvalidInputException("Full name must have at least 2 letters.");
        }
        if (e.getFullName().indexOf(',') >= 0) {           // ',' separates fields in the file
            throw new InvalidInputException("Full name may not contain a comma.");
        }
        if (!isDigits(e.getPhone(), 10, 10)) {
            throw new InvalidInputException("Phone must be exactly 10 digits.");
        }
        // ASSUMPTION (not in the spec): a bank account number is 4 to 15 digits.
        if (!isDigits(e.getBankAccount(), 4, 15)) {
            throw new InvalidInputException("Bank account must be 4 to 15 digits.");
        }
        if (e.getEmployeeNumber() <= 0) {
            throw new InvalidInputException("Employee number must be a positive number.");
        }
        if (e.getRole() == null) {
            throw new InvalidInputException("Role is missing.");
        }
        if (!branchExists(e.getBranchId())) {
            throw new InvalidInputException("Branch " + e.getBranchId() + " does not exist.");
        }
    }

    /**
     * Asks TeamMember#4's InventoryService if the branch exists (Team API: getAllBranches).
     * Safe to call while holding our lock: InventoryService never calls EmployeeService,
     * so the two locks are always taken in the same order and cannot deadlock (lecture 09).
     */
    private boolean branchExists(int branchId) {
        Vector<Branch> branches = InventoryService.getInstance().getAllBranches();
        for (Branch b : branches) {
            if (b.getId() == branchId) return true;
        }
        return false;
    }

    /** @return true if text has only digits and its length is between min and max */
    private static boolean isDigits(String text, int min, int max) {
        if (text == null || text.length() < min || text.length() > max) return false;
        for (int i = 0; i < text.length(); i++) {
            if (!Character.isDigit(text.charAt(i))) return false;   // lecture 01
        }
        return true;
    }
}
