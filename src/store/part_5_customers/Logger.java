package store.part_5_customers;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.Vector;
import java.util.concurrent.ArrayBlockingQueue;

import store.common.ChatMessage;
import store.common.LogType;

/**
 * Writes the action logs (requirement 10) and saved chats. Singleton (lecture 08):
 * use {@code Logger.getInstance()}.
 * <p>
 * Producer-consumer (lecture 09): any client thread calls {@link #log}, which only drops
 * a {@link LogEntry} into a queue and returns at once. One writer thread takes entries out
 * one by one and appends each to data/logs/&lt;TYPE&gt;.log. Because only that one thread
 * writes the log files, two threads never write the same file together, and a caller
 * holding its own lock (Part 3 does) never waits for the disk.
 * <p>
 * Owner: TeamMember#5. log and saveChat are fixed by the Team API.
 */
public class Logger {
    /** Folder of the log files, one file per LogType. */
    private static final String LOG_FOLDER = "data/logs";
    /** Folder of the saved chats, one file per chat. */
    private static final String CHAT_FOLDER = "data/chats";
    /** How many entries may wait for the writer before new ones are dropped. */
    private static final int QUEUE_SIZE = 1000;

    private static Logger instance = new Logger();

    // ArrayBlockingQueue is listed in lecture 09's agenda (no slides there): a fixed-size
    // queue that is already thread safe. offer() adds without waiting; take() waits until
    // there is something to take.
    private final ArrayBlockingQueue<LogEntry> queue = new ArrayBlockingQueue<LogEntry>(QUEUE_SIZE);
    private final Thread writer;

    /** Private: only getInstance gives out the one Logger (Singleton). Starts the writer. */
    private Logger() {
        makeFolder(LOG_FOLDER);
        makeFolder(CHAT_FOLDER);
        writer = new Thread(new Runnable() {
            public void run() {
                writerLoop();
            }
        });
        writer.setDaemon(true);   // a daemon thread does not keep the program running after main ends
        writer.start();
    }

    /** @return the one Logger of the server */
    public static Logger getInstance() {
        return instance;
    }

    /**
     * Records one action. Never blocks and never throws, so it is safe to call
     * while holding a lock: it only adds the entry to the queue.
     *
     * @param type which log the action belongs to
     * @param text what happened, one line
     */
    public void log(LogType type, String text) {
        if (type == null) {
            return;
        }
        LogEntry entry = new LogEntry(type, LocalDateTime.now(), oneLine(text));
        if (!queue.offer(entry)) {      // offer returns false when the queue is full
            System.out.println("Log queue is full, entry dropped: " + entry.toLine());
        }
    }

    /**
     * Saves the text of one chat to data/chats/&lt;chatId&gt;.txt, one message per line
     * (time,fromName,text), and writes a CHAT log entry. Saving the same chat again
     * replaces the file. Never throws: a write error is printed on the server console.
     * <p>
     * Runs in the caller's thread. synchronized so two saves never write at the same time.
     *
     * @param chatId   the chat's ID, used as the file name
     * @param messages the chat lines, oldest first
     */
    public synchronized void saveChat(String chatId, Vector<ChatMessage> messages) {
        File f = new File(CHAT_FOLDER, chatId + ".txt");
        PrintWriter pw = null;
        int count = 0;
        try {
            pw = new PrintWriter(f);
            synchronized (messages) {           // lecture 09: loop over a shared Vector inside synchronized
                for (ChatMessage m : messages) {
                    m.save(pw);
                    count++;
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Could not save chat " + chatId + ": " + e.getMessage());
            return;
        } finally {
            if (pw != null) {
                pw.close();
            }
        }
        log(LogType.CHAT, "Chat " + chatId + " saved (" + count + " messages)");
    }

    /**
     * Stops the writer thread after it has written every entry still in the queue, and
     * waits for it to finish (lecture 09: interrupt and join). Call once when the server
     * shuts down. Not in the Team API yet: proposed for Part 1's shutdown.
     */
    public void shutdown() {
        writer.interrupt();
        try {
            writer.join();
        } catch (InterruptedException e) {
            // We were interrupted while waiting; the writer still finishes on its own.
        }
    }

    /**
     * The writer thread's loop: take the next entry (waiting if there is none) and write it.
     * When interrupted, write what is left in the queue and end.
     */
    private void writerLoop() {
        while (true) {
            try {
                write(queue.take());
            } catch (InterruptedException e) {
                LogEntry left = queue.poll();   // poll returns null when the queue is empty
                while (left != null) {
                    write(left);
                    left = queue.poll();
                }
                return;
            }
        }
    }

    /**
     * Adds one entry at the end of its log file. Only the writer thread calls this.
     *
     * @param entry the entry to write
     */
    private void write(LogEntry entry) {
        File f = new File(LOG_FOLDER, entry.getType() + ".log");
        PrintWriter pw = null;
        try {
            // NOT FROM LECTURES: lecture 04 opens a PrintWriter on a File, which empties the
            // file. FileWriter(file, true) opens it in "append" mode instead, so old log lines
            // stay after a server restart. The PrintWriter part is the same as lecture 04.
            pw = new PrintWriter(new FileWriter(f, true));
            entry.save(pw);
        } catch (IOException e) {
            System.out.println("Could not write to " + f.getPath() + ": " + e.getMessage());
        } finally {
            if (pw != null) {
                pw.close();
            }
        }
    }

    /**
     * Creates a folder if it does not exist yet.
     *
     * @param path the folder's path
     */
    private static void makeFolder(String path) {
        File folder = new File(path);
        if (!folder.exists()) {
            // NOT FROM LECTURES: mkdirs() creates the folder (and data/ if missing).
            // Lecture 04 shows File and exists(); new PrintWriter fails if the folder is missing.
            folder.mkdirs();
        }
    }

    /**
     * Makes sure a log text stays on one line, so each entry is exactly one line in the file.
     *
     * @param text the text, may be null
     * @return the text with line breaks replaced by spaces
     */
    private static String oneLine(String text) {
        if (text == null) {
            return "";
        }
        return text.replace('\n', ' ').replace('\r', ' ');
    }
}
