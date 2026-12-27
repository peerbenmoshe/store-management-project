package store.common;

/**
 * מחלקת קבועים וכלי עזר עבור פרוטוקול התקשורת בין הלקוח לשרת.
 * כל הודעה נשלחת כשורת טקסט אחת, כאשר השדות מופרדים בתו '|'.
 */
public final class Protocol {

    // תווי הפרדה מוסכמים של הפרוטוקול
    public static final String DELIM = "|";
    public static final String SPLIT_REGEX = "\\|";
    public static final String LIST_DELIM = ";";
    public static final String ITEM_DELIM = ",";

    // קידומות לתשובות ולהודעות מהשרת אל הלקוח
    public static final String OK = "OK";
    public static final String ERROR = "ERROR";
    public static final String PUSH = "PUSH";

    // סוגי הודעות דחיפה (PUSH) שהשרת שולח ללקוח בזמן אמת ללא בקשה
    public static final String PUSH_STOCK = "STOCK";
    public static final String PUSH_CUSTOMER = "CUSTOMER";
    public static final String PUSH_CHAT_START = "CHAT_START";
    public static final String PUSH_CALLBACK = "CALLBACK";
    public static final String PUSH_INFO = "INFO";

    // פקודת בדיקה של חלק 1 (ליבה ורשת)
    public static final String CMD_PING = "PING";

    // פקודות חלק 2 - התחברות, אדמין והרשאות
    public static final String CMD_LOGIN = "LOGIN";
    public static final String CMD_LOGOUT = "LOGOUT";
    public static final String CMD_USER_ADD = "USER_ADD";
    public static final String CMD_POLICY_SET = "POLICY_SET";

    // פקודות חלק 3 - ניהול עובדים ודוחות מכירה
    public static final String CMD_EMP_ADD = "EMP_ADD";
    public static final String CMD_EMP_UPDATE = "EMP_UPDATE";
    public static final String CMD_EMP_REMOVE = "EMP_REMOVE";
    public static final String CMD_EMP_LIST = "EMP_LIST";
    public static final String CMD_REPORT_BRANCH = "REPORT_BRANCH";
    public static final String CMD_REPORT_PRODUCTS = "REPORT_PRODUCTS";
    public static final String CMD_REPORT_CATEGORIES = "REPORT_CATEGORIES";
    public static final String CMD_REPORT_DAILY = "REPORT_DAILY";

    // פקודות חלק 4 - מלאי סניף ומכירות
    public static final String CMD_STOCK_LIST = "STOCK_LIST";
    public static final String CMD_SELL = "SELL";
    public static final String CMD_RESTOCK = "RESTOCK";

    // פקודות חלק 5 - ניהול לקוחות הרשת
    public static final String CMD_CUST_ADD = "CUST_ADD";
    public static final String CMD_CUST_UPDATE = "CUST_UPDATE";
    public static final String CMD_CUST_LIST = "CUST_LIST";

    // פקודות חלק 6 - צ'אט ישיר בין לקוחות (הטקסט אינו עובר דרך השרת)
    public static final String CMD_CHAT_READY = "CHAT_READY";
    public static final String CMD_CHAT_REQUEST = "CHAT_REQUEST";
    public static final String CMD_CHAT_LEAVE = "CHAT_LEAVE";
    public static final String CMD_CHAT_LIST = "CHAT_LIST";
    public static final String CMD_CHAT_JOIN = "CHAT_JOIN";
    public static final String CMD_CHAT_CALLBACK = "CHAT_CALLBACK";
    public static final String CMD_CHAT_SAVE = "CHAT_SAVE";

    // בנאי פרטי כדי למנוע יצירת אובייקט ממחלקת הקבועים
    private Protocol() {
    }

    /**
     * מנקה טקסט שהמשתמש הקליד לפני שליחה לשרת.
     * מחליפה תווי הפרדה אסורים (|, ;, ,) וירידות שורה ברווח כדי לא לשבור את הפרוטוקול.
     */
    public static String sanitize(String input) {
        if (input == null) {
            return "";
        }
        return input
                .replace("|", " ")
                .replace(";", " ")
                .replace(",", " ")
                .replace("\r", " ")
                .replace("\n", " ")
                .trim();
    }

    /**
     * מפרקת שורת פרוטוקול אחת למערך של שדות לפי התו '|'.
     */
    public static String[] split(String line) {
        if (line == null) {
            return new String[0];
        }
        return line.split(SPLIT_REGEX, -1);
    }

    /**
     * מחברת מספר שדות לשורת פרוטוקול אחת המופרדת בתו '|'.
     */
    public static String build(String... parts) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                sb.append(DELIM);
            }
            sb.append(parts[i] == null ? "" : parts[i]);
        }
        return sb.toString();
    }
}
