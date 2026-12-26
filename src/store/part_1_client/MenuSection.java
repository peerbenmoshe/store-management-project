package store.part_1_client;

import store.common.Role;
import java.util.Scanner;

/**
 * ממשק המייצג סעיף (תת-תפריט) בתפריט הראשי של לקוח הקונסול.
 * כל חלק בצוות מממש ממשק זה ורושם את התפריט שלו דרך ClientMain.registerMenu.
 */
public interface MenuSection {

    /**
     * מחזיר את כותרת הסעיף כפי שתוצג בתפריט הראשי.
     */
    String getTitle();

    /**
     * קובע האם למשתמש עם התפקיד הנתון מותר לראות ולהשתמש בסעיף זה.
     */
    boolean isAllowed(Role role, boolean admin);

    /**
     * מפעיל את לולאת התת-תפריט של הסעיף כאשר המשתמש בוחר בו.
     */
    void run(Scanner in);
}
