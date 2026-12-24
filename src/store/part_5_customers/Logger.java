package store.part_5_customers;

import java.util.Vector;

import store.common.ChatMessage;
import store.common.LogType;

/**
 * Writes the action logs (requirement 10) and saved chats. Singleton (lecture 08):
 * use {@code Logger.getInstance()}.
 * <p>
 * STUB: prints to the console instead of writing files. The real version puts each
 * entry in a queue and one writer thread appends it to data/logs/&lt;TYPE&gt;.log.
 * Signatures are final (Team API); callers' code will not change.
 * <p>
 * Owner: TeamMember#5.
 */
public class Logger {
    private static Logger instance = new Logger();

    /** Private: only getInstance gives out the one Logger (Singleton). */
    private Logger() {
    }

    /** @return the one Logger of the server */
    public static Logger getInstance() {
        return instance;
    }

    /**
     * Records one action. Never blocks and never throws, so it is safe to call
     * while holding a lock.
     *
     * @param type which log the action belongs to
     * @param text what happened, one line
     */
    public void log(LogType type, String text) {
        System.out.println("[LOG " + type + "] " + text);
    }

    /**
     * Saves the text of one chat, for Part 6.
     *
     * @param chatId   the chat's ID, used as the file name
     * @param messages the chat lines, oldest first
     */
    public void saveChat(String chatId, Vector<ChatMessage> messages) {
        System.out.println("[CHAT SAVE] chat " + chatId + ", " + messages.size() + " messages");
    }
}
