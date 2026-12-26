package store.common;

/**
 * The kinds of actions the system writes to a log (requirement 10).
 * Each type has its own file: data/logs/&lt;TYPE&gt;.log.
 * <p>
 * Owner: TeamMember#5. The values are fixed by the Team API.
 */
public enum LogType {
    /** An employee logged in or out. */
    LOGIN,
    /** An employee was added, updated or removed. */
    EMPLOYEE,
    /** A customer was added or updated. */
    CUSTOMER,
    /** A sale was made. */
    SALE,
    /** A chat started, ended, was joined or was saved. */
    CHAT
}
