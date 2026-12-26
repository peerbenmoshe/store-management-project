package store.part_1_client;

/**
 * ממשק האזנה להודעות דחיפה (PUSH) שמגיעות מהשרת בזמן אמת (תבנית Observer).
 * מופעל מתוך חוט ההאזנה ברקע עבור כל שורה שמתחילה ב-"PUSH|".
 */
public interface PushListener {

    /**
     * מתודה שמופעלת ברגע שהגיעה הודעת PUSH מתאימה.
     * fields[0] = "PUSH", fields[1] = סוג ההודעה (למשל STOCK, CUSTOMER, CHAT, INFO).
     */
    void onPush(String[] fields);
}
