package store.common;

/**
 * חריגה שנזרקת כאשר התקבלה פקודה לא מוכרת, פורמט שגוי או קלט לא תקין מהמשתמש.
 */
public class InvalidInputException extends StoreException {

    /**
     * בנאי המקבל הודעה המתארת מה לא תקין בקלט.
     */
    public InvalidInputException(String message) {
        super(message);
    }
}
