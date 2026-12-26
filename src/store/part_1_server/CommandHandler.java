package store.part_1_server;

import store.common.StoreException;

/**
 * ממשק לטיפול בפקודה אחת המגיעה מהלקוח (תבנית עיצוב Command).
 * כל חלק בצוות מממש את הממשק עבור הפקודות שלו ורושם אותן ב-RequestRouter.
 */
public interface CommandHandler {

    /**
     * מטפל בפקודה שהתקבלה מהלקוח.
     * fields[0] הוא שם הפקודה עצמה.
     * המחרוזת המוחזרת תישלח ללקוח עם הקידומת "OK|".
     * במקרה של שגיאה יש לזרוק StoreException והשרת ישלח "ERROR|" + ההודעה.
     */
    String handle(ClientHandler client, String[] fields) throws StoreException;
}
