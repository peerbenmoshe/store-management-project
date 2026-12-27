package store.part_1_server;

import store.common.Protocol;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Vector;

/**
 * השרת הראשי של מערכת ניהול רשת החנויות.
 * מקבל חיבורים מרובים במקביל, מנהל את רשימת המחוברים ומבצע שידור הודעות (Broadcast / Observer).
 */
public class Server {
    public static final int DEFAULT_PORT = 7000;

    /**
     * ממשק האזנה לניתוק לקוח (מאפשר לחלק 2 וחלק 6 לשחרר סשן וצ'אט פתוח בעת ניתוק פתאומי).
     */
    public interface DisconnectListener {
        void onDisconnect(ClientHandler client);
    }

    // אוסף כל החיבורים הפעילים כרגע בשרת
    private static final Vector<ClientHandler> allConnections = new Vector<>();
    private static final Vector<DisconnectListener> disconnectListeners = new Vector<>();

    private final int port;
    private ServerSocket serverSocket;
    private volatile boolean running;

    /**
     * בנאי המקבל את מספר הפורט שעליו השרת יאזין.
     */
    public Server(int port) {
        this.port = port;
    }

    /**
     * שולח הודעת PUSH לכל העובדים המחוברים באותו סניף (תבנית Observer).
     * הלולאה מוגנת ב-synchronized כדי למנוע שגיאה אם לקוח מתחבר או מתנתק באמצע המעבר.
     */
    public static void sendToBranch(int branchId, String line) {
        synchronized (allConnections) {
            for (ClientHandler ch : allConnections) {
                if (ch.getBranchId() == branchId) {
                    ch.send(line);
                }
            }
        }
    }

    /**
     * שולח הודעת PUSH לכל הלקוחות המחוברים בכל הרשת.
     */
    public static void sendToAll(String line) {
        synchronized (allConnections) {
            for (ClientHandler ch : allConnections) {
                ch.send(line);
            }
        }
    }

    /**
     * רושם מאזין שיופעל אוטומטית כאשר לקוח מתנתק מהשרת.
     */
    public static void addDisconnectListener(DisconnectListener listener) {
        if (listener != null) {
            disconnectListeners.add(listener);
        }
    }

    /**
     * מחזיר את מספר הלקוחות המחוברים כרגע לשרת.
     */
    public static int getConnectionCount() {
        synchronized (allConnections) {
            return allConnections.size();
        }
    }

    /**
     * מסיר לקוח שהתנתק מהרשימה ומעדכן את כל המאזינים (נקרא מ-finally של ClientHandler).
     */
    static void handleDisconnect(ClientHandler handler) {
        synchronized (allConnections) {
            allConnections.remove(handler);
        }
        synchronized (disconnectListeners) {
            for (DisconnectListener listener : disconnectListeners) {
                try {
                    listener.onDisconnect(handler);
                } catch (Exception ignored) {
                }
            }
        }
    }

    /**
     * רושם את פקודת הבדיקה של הליבה ואת שאר מודולי הצוות בנתב הבקשות.
     */
    public void registerModules() {
        // פקודת בדיקה עצמאית לחלק 1 - מחזירה pong לכל בקשת PING
        RequestRouter.getInstance().register(Protocol.CMD_PING, (client, fields) -> "pong");

        // חיבור שאר חלקי הצוות (להסיר הערה לאחר מיזוג הענפים של שאר החברים):
        // AuthModule.registerAll();
        // EmployeeModule.registerAll();
        // InventoryModule.registerAll();
        // CustomerModule.registerAll();
        // ChatModule.registerAll();
        // ReportModule.registerAll();

        // רישום השירותים לשמירה וטעינה אוטומטית מקבצים:
        // DataStore.getInstance().register(EmployeeService.getInstance());
        // DataStore.getInstance().register(InventoryService.getInstance());
        // DataStore.getInstance().register(CustomerService.getInstance());
    }

    /**
     * מפעיל את השרת, טוען נתונים ומתחיל לקבל חיבורים בלולאה.
     */
    public void start() throws IOException {
        registerModules();
        DataStore.getInstance().loadAll();

        serverSocket = new ServerSocket(port);
        running = true;
        System.out.println("Server started on port " + serverSocket.getLocalPort());

        while (running) {
            try {
                Socket clientSocket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(clientSocket);
                synchronized (allConnections) {
                    allConnections.add(handler);
                }
                new Thread(handler).start();
            } catch (IOException e) {
                if (running) {
                    System.err.println("Error accepting client: " + e.getMessage());
                }
            }
        }
    }

    /**
     * מחזיר את הפורט הפעיל בפועל (שימושי בעיקר בבדיקות אוטומטיות).
     */
    public int getLocalPort() {
        return serverSocket != null ? serverSocket.getLocalPort() : -1;
    }

    /**
     * כיבוי נקי של השרת: מודיע לכל הלקוחות, סוגר חיבורים ושומר את כל הנתונים לקבצים.
     */
    public void stop() {
        if (!running) {
            return;
        }
        running = false;
        sendToAll(Protocol.build(Protocol.PUSH, Protocol.PUSH_INFO, "Server is shutting down"));

        synchronized (allConnections) {
            for (ClientHandler ch : allConnections) {
                ch.close();
            }
            allConnections.clear();
        }

        DataStore.getInstance().saveAll();

        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException ignored) {
        }
        System.out.println("Server stopped cleanly.");
    }

    /**
     * נקודת הכניסה הראשית להפעלת השרת.
     */
    public static void main(String[] args) {
        Server server = new Server(DEFAULT_PORT);

        // מבטיח שמירת נתונים וכיבוי מסודר גם בעת עצירת התוכנית
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));

        try {
            server.start();
        } catch (IOException e) {
            System.err.println("Failed to start server: " + e.getMessage());
        }
    }
}
