package store.part_1_server;

import store.common.Employee;
import store.common.Protocol;
import store.common.StoreException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * מטפל בחיבור של לקוח יחיד מול השרת ורץ בחוט (Thread) נפרד.
 * קורא פקודות מהלקוח, מעביר לנתב, תופס חריגות ושולח תשובות חזרה.
 */
public class ClientHandler implements Runnable {
    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;

    // פרטי המשתמש המחובר בחיבור הזה (מתמלאים רק אחרי התחברות מוצלחת בחלק 2)
    private Employee employee;
    private boolean admin;

    /**
     * בנאי המקבל את ה-Socket של הלקוח שהתחבר ומאתחל את ערוצי הקלט והפלט מראש,
     * כך שהלקוח מוכן לקבל הודעות PUSH מיד עם ההוספה ל-Server.
     */
    public ClientHandler(Socket socket) throws IOException {
        this.socket = socket;
        try {
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            this.out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        } catch (IOException e) {
            close();
            throw e;
        }
    }

    /**
     * מחזיר את העובד המחובר בחיבור זה (או null לפני התחברות).
     */
    public synchronized Employee getEmployee() {
        return employee;
    }

    /**
     * מחזיר את כתובת ה-IP של הלקוח המחובר, עבור צ'אט ישיר בין לקוחות (חלק 6).
     */
    public String getRemoteHost() {
        if (socket == null || socket.getInetAddress() == null) {
            return "";
        }
        return socket.getInetAddress().getHostAddress();
    }

    /**
     * מגדיר את העובד המחובר (נקרא מתוך מנגנון ההתחברות של חלק 2 בלבד).
     */
    public synchronized void setEmployee(Employee e) {
        this.employee = e;
    }

    /**
     * מחזיר true אם למשתמש המחובר יש הרשאות אדמין.
     */
    public synchronized boolean isAdmin() {
        return admin;
    }

    /**
     * מגדיר האם המשתמש הוא אדמין (נקרא מתוך מנגנון ההתחברות של חלק 2 בלבד).
     */
    public synchronized void setAdmin(boolean admin) {
        this.admin = admin;
    }

    /**
     * מחזיר את מזהה הסניף של העובד המחובר, או -1 אם עדיין לא התחבר.
     */
    public synchronized int getBranchId() {
        return employee != null ? employee.getBranchId() : -1;
    }

    /**
     * שולח שורת טקסט אחת ללקוח בצורה בטוחה לריבוי חוטים (synchronized),
     * כדי שתשובה רגילה והודעת PUSH לא יתערבבו באותו רגע.
     */
    public synchronized void send(String line) {
        if (out != null && !socket.isClosed()) {
            out.println(line);
        }
    }

    /**
     * סוגר את החיבור של הלקוח באופן יזום.
     */
    public void close() {
        try {
            if (!socket.isClosed()) {
                socket.close();
            }
        } catch (IOException ignored) {
        }
    }

    /**
     * לולאת העבודה הראשית של הלקוח: מאזינה לשורות נכנסות עד לניתוק.
     */
    @Override
    public void run() {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                try {
                    String reply = RequestRouter.getInstance().route(this, line);
                    String safeReply = (reply == null) ? "" : reply;
                    send(Protocol.OK + Protocol.DELIM + safeReply);
                } catch (StoreException e) {
                    send(Protocol.ERROR + Protocol.DELIM + e.getMessage());
                } catch (Exception e) {
                    send(Protocol.ERROR + Protocol.DELIM + "Internal server error: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            // הלקוח התנתק או שהחיבור נסגר
        } finally {
            // בלוק finally מבטיח הסרה מרשימת המחוברים וסגירת משאבים גם בעת קריסה
            Server.handleDisconnect(this);
            closeQuietly();
        }
    }

    private void closeQuietly() {
        try {
            if (in != null) {
                in.close();
            }
        } catch (IOException ignored) {
        }
        if (out != null) {
            out.close();
        }
        close();
    }
}
