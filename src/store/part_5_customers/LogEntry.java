package store.part_5_customers;

import java.io.PrintWriter;
import java.time.LocalDateTime;

import store.common.LogType;

/**
 * One line waiting to be written to a log file: which log, when and what happened.
 * Logger puts LogEntry objects in its queue; the writer thread takes them out.
 * <p>
 * Immutable (all fields final), so it can move between threads safely (lecture 09).
 * File format (lecture 04), one line in data/logs/&lt;TYPE&gt;.log:
 * <pre>time,text</pre>
 * <p>
 * Owner: TeamMember#5. Used only inside this package.
 */
class LogEntry {
    private final LogType type;
    private final LocalDateTime time;
    private final String text;

    /**
     * Creates an entry.
     *
     * @param type which log file the entry goes to
     * @param time when the action happened (seconds are dropped: yyyy-MM-ddTHH:mm)
     * @param text what happened, one line
     */
    LogEntry(LogType type, LocalDateTime time, String text) {
        this.type = type;
        this.time = time.withSecond(0).withNano(0);
        this.text = text;
    }

    /** @return which log file the entry goes to */
    LogType getType() {
        return type;
    }

    /** @return the entry as one line: time,text */
    String toLine() {
        return time + "," + text;
    }

    /**
     * Writes this entry as one line (lecture 04).
     *
     * @param pw an open PrintWriter; the caller closes it
     */
    void save(PrintWriter pw) {
        pw.println(toLine());
    }
}
