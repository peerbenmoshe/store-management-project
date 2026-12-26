package store.part_1_server;

import store.common.InvalidInputException;
import store.common.Protocol;
import store.common.StoreException;

import java.util.HashMap;

/**
 * נתב הבקשות של השרת (Singleton + תבנית Command).
 * מקשר בין מילת הפקודה (למשל PING או SELL) לבין האובייקט שמטפל בה.
 */
public class RequestRouter {
    private static RequestRouter instance;
    private final HashMap<String, CommandHandler> handlers = new HashMap<>();

    private RequestRouter() {
    }

    /**
     * מחזיר את המופע היחיד של נתב הבקשות.
     */
    public static synchronized RequestRouter getInstance() {
        if (instance == null) {
            instance = new RequestRouter();
        }
        return instance;
    }

    /**
     * רושם מטפל (CommandHandler) עבור מילת פקודה מסוימת.
     */
    public synchronized void register(String command, CommandHandler handler) {
        if (command == null || command.trim().isEmpty() || handler == null) {
            throw new IllegalArgumentException("Command name and handler must not be null");
        }
        handlers.put(command.trim().toUpperCase(), handler);
    }

    /**
     * מפצל שורה שהגיעה מהלקוח, מוצא את המטפל המתאים ומפעיל אותו.
     */
    public String route(ClientHandler client, String line) throws StoreException {
        if (line == null || line.trim().isEmpty()) {
            throw new InvalidInputException("Empty request");
        }

        String[] fields = Protocol.split(line.trim());
        String command = fields[0].toUpperCase();

        // שולפים את המטפל בתוך synchronized, ומריצים אותו בחוץ כדי לא לחסום לקוחות אחרים
        CommandHandler handler;
        synchronized (this) {
            handler = handlers.get(command);
        }

        if (handler == null) {
            throw new InvalidInputException("Unknown command: " + command);
        }

        return handler.handle(client, fields);
    }
}
