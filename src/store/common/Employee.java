package store.common;

import java.util.Objects;

/**
 * STUB זמני (הבעלים של הקובץ הוא TeamMember#3 - עובדים ודוחות).
 * מייצג עובד במערכת לפי סדר השדות והחתימות ב-Team API,
 * כדי שחלק 1 יוכל להתקמפל ולעבוד עוד לפני מיזוג חלק 3.
 */
public class Employee {
    private final String id;             // תעודת זהות
    private final String fullName;       // שם מלא
    private final String phone;          // מספר טלפון
    private final String bankAccount;    // מספר חשבון בנק
    private final int branchId;          // מזהה הסניף שאליו שייך העובד
    private final int employeeNumber;    // מספר עובד ייחודי
    private final Role role;             // תפקיד העובד

    /**
     * בנאי המאתחל את כל פרטי העובד לפי סדר השדות ב-Team API.
     */
    public Employee(String id, String fullName, String phone, String bankAccount,
                    int branchId, int employeeNumber, Role role) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.bankAccount = bankAccount;
        this.branchId = branchId;
        this.employeeNumber = employeeNumber;
        this.role = role;
    }

    // מתודות גישה (Getters) לפרטי העובד
    public String getId() { return id; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getBankAccount() { return bankAccount; }
    public int getBranchId() { return branchId; }
    public int getEmployeeNumber() { return employeeNumber; }
    public Role getRole() { return role; }

    /**
     * השוואת שני עובדים לפי מספר העובד הייחודי (נדרש עבור אוספים כמו Vector ו-HashMap).
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Employee)) return false;
        Employee other = (Employee) o;
        return employeeNumber == other.employeeNumber;
    }

    /**
     * חישוב קוד גיבוב לפי מספר העובד, בהתאמה למתודת equals.
     */
    @Override
    public int hashCode() {
        return Objects.hash(employeeNumber);
    }
}
