package store.common;

import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.Scanner;

/** One chat line: who wrote it, the text and when. Stored as time,fromName,text. */
public class ChatMessage {
    private final String fromName;
    private final String text;
    private final LocalDateTime time;

    public ChatMessage(String fromName, String text, LocalDateTime time) {
        this.fromName = fromName;
        this.text = text;
        this.time = time.withSecond(0).withNano(0);
    }

    /** Reads one time,fromName,text line. */
    public ChatMessage(Scanner s) {
        String[] fields = s.nextLine().split(",");
        this.time = LocalDateTime.parse(fields[0]);
        this.fromName = fields[1];
        this.text = fields[2];
    }

    public String getFromName() { return fromName; }

    public String getText() { return text; }

    public LocalDateTime getTime() { return time; }

    /** time,fromName,text: the same record in the file and in CHAT_SAVE. */
    public String toLine() {
        return time + "," + fromName + "," + text;
    }

    public void save(PrintWriter pw) {
        pw.println(toLine());
    }
}
