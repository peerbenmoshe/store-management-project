package store.common;

/**
 * חריגת בסיס עבור כל השגיאות במערכת.
 * כל שאר החריגות יורשות ממנה, כדי שהשרת יוכל לתפוס את כולן במקום אחד
 * ולשלוח ללקוח הודעת שגיאה ברורה וקריאה.
 */
public class StoreException extends Exception {

    /**
     * בנאי המקבל הודעת שגיאה שתוצג ישירות למשתמש בקונסול.
     */
    public StoreException(String message) {
        super(message);
    }
}
