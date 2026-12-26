package store.common;

/**
 * חריגה שנזרקת כאשר פריט מבוקש לא נמצא במערכת
 * (למשל: מוצר, לקוח, עובד או צ'אט).
 */
public class NotFoundException extends StoreException {

    /**
     * בנאי המקבל הודעה המתארת מה לא נמצא.
     */
    public NotFoundException(String message) {
        super(message);
    }
}
