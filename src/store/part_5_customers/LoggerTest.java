package store.part_5_customers;

import java.io.File;
import java.io.FileNotFoundException;
import java.time.LocalDateTime;
import java.util.Scanner;
import java.util.Vector;

import store.common.ChatMessage;
import store.common.LogType;

/**
 * Small test for Logger, run before the network is connected:
 * {@code java -cp out store.part_5_customers.LoggerTest}
 * <p>
 * Three threads log at the same time (like three clients), a chat is saved, the logger
 * is shut down, and then every file is printed. Expected: 5 lines in each of
 * LOGIN.log, EMPLOYEE.log and SALE.log (more if run before), none mixed together,
 * plus one CHAT line and the chat file with 2 messages.
 */
public class LoggerTest {

    /**
     * Runs the test.
     *
     * @param args not used
     * @throws InterruptedException if interrupted while waiting for the threads
     */
    public static void main(String[] args) throws InterruptedException {
        Thread t1 = startLogging(LogType.LOGIN, "user logged in");
        Thread t2 = startLogging(LogType.EMPLOYEE, "employee added");
        Thread t3 = startLogging(LogType.SALE, "sale made");
        t1.join();
        t2.join();
        t3.join();

        Vector<ChatMessage> chat = new Vector<ChatMessage>();
        chat.add(new ChatMessage("Dana", "Do you have size M?", LocalDateTime.now()));
        chat.add(new ChatMessage("Avi", "Yes 3 left", LocalDateTime.now()));
        Logger.getInstance().saveChat("test", chat);

        Logger.getInstance().log(LogType.CUSTOMER, "two\nlines become one");
        Logger.getInstance().shutdown();       // writes everything left, then stops

        printFile("data/logs/LOGIN.log");
        printFile("data/logs/EMPLOYEE.log");
        printFile("data/logs/SALE.log");
        printFile("data/logs/CUSTOMER.log");
        printFile("data/logs/CHAT.log");
        printFile("data/chats/test.txt");
    }

    /** Starts a thread that logs 5 entries of one type. */
    private static Thread startLogging(final LogType type, final String text) {
        Thread t = new Thread(new Runnable() {
            public void run() {
                for (int i = 1; i <= 5; i++) {
                    Logger.getInstance().log(type, text + " #" + i);
                }
            }
        });
        t.start();
        return t;
    }

    /** Prints a file's lines (lecture 04: reading with Scanner). */
    private static void printFile(String path) {
        System.out.println("--- " + path);
        Scanner s = null;
        try {
            s = new Scanner(new File(path));
            while (s.hasNextLine()) {
                System.out.println(s.nextLine());
            }
        } catch (FileNotFoundException e) {
            System.out.println("MISSING: " + path);
        } finally {
            if (s != null) {
                s.close();
            }
        }
    }
}
