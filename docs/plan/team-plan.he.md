# פרויקט הסיום: תוכנית צוות

Dec 3, 2026 · @Pe'er Ben Moshe

## הפרויקט במילים פשוטות

אנחנו בונים מערכת ניהול לרשת חנויות בגדים. זו תוכנת שרת אחת, ועוד תוכנת קונסול שכל עובד מריץ על המחשב שלו. השרת הוא כמו המשרד הראשי: הוא שומר את כל הנתונים. כל תוכנת קונסול היא כמו קו טלפון למשרד הראשי. העובדים מבקשים ממנו דברים, והמשרד הראשי יכול גם להתקשר אליהם עם חדשות (שינוי במלאי, לקוח חדש, בקשת צ'אט).

המסמך הוא קובץ ה-PDF של הקורס "פרוייקט סיכום בגאווה" (HIT, המרצה רועי זימון, סמסטר א' 2026). עשר הדרישות שלו במילים פשוטות:

| מס' | דרישה | במילים פשוטות |
| --- | --- | --- |
| 1 | שרת-לקוח | שרת אחד, והרבה לקוחות קונסול שמדברים איתו ברשת באותו זמן |
| 2 | התחברות | התחברות עם שם משתמש וסיסמה. אותו משתמש לא יכול להיות מחובר משני מחשבים |
| 3 | מסך אדמין | אדמין יוצר חשבונות עובדים וקובע את כללי הסיסמה |
| 4 | תצוגת סניף | אחרי ההתחברות רואים רק את הנתונים של הסניף שלך, ומה שרואים תלוי בתפקיד |
| 5 | מלאי | לכל סניף מלאי משלו. אפשר לראות אותו, לקנות (לחדש מלאי) ולמכור. כל מי שבסניף רואה את השינויים מיד |
| 6 | לקוחות | רשימת לקוחות אחת לכל הרשת: שם, ת.ז, טלפון וסוג (חדש, חוזר, VIP). כל סוג הוא מחלקה משלו עם מבצע משלו, וקנייה משתמשת במבצע של סוג הלקוח |
| 7 | דוחות | מכירות לפי סניף, לפי מוצר ולפי קטגוריה, ודוח יומי. הדוחות נפתחים ב-Notepad |
| 8 | עובדים | ניהול עובדים: שם, ת.ז, טלפון, חשבון בנק, סניף, מספר עובד, תפקיד (מנהל משמרת, קופאי, מוכר) |
| 9 | צ'אט | צ'אט אחד על אחד עם עובד בסניף אחר. אם אף אחד לא פנוי, מחכים בתור ומקבלים חזרה כשמישהו מתפנה. מנהל משמרת יכול להצטרף לצ'אט. חייב להשתמש ב-design pattern |
| 10 | לוגים | רישום כל פעולה חשובה לפי סוג: עובדים, לקוחות, מכירות, צ'אטים (עם אפשרות לשמור את תוכן הצ'אט) |

מעבר לעשר הדרישות, הקוד חייב להיות נקי, מונחה עצמים ומתועד, והמרצה עשוי לבקש קבצי בדיקה.

## המלצות

הסיכון הכי גדול עם 6 אנשים הוא לא הקוד עצמו. הוא שישה חלקים שלא מתחברים בסוף. רוב הטיפים כאן נועדו למנוע את זה.

1. **בונים עם מה שהקורס לימד.** המרצה בודק מול ההרצאות ועשוי לבחון אתכם עליהן. כל כלי בתוכנית הזו מגיע מהרצאות 01 עד 10 (ראו את מפת ההרצאות למטה). איפה שמשהו מגיע מחוץ להרצאות, התוכנית אומרת את זה, ומי שמשתמש בו חייב לדעת להסביר אותו.
2. **מסכמים על החוזים המשותפים בשבוע 1, לפני שמישהו כותב פיצ'רים.** אלה מחלקות הישויות, פורמט ההודעות בין הלקוח לשרת, פורמט הקבצים ושמות ה-packages. שינוי שלהם מאוחר יותר שובר לכולם.
3. **מריצים גרסה דקה מקצה לקצה מוקדם.** מתחילים מהשרת של הרצאה 10 ומגדלים אותו: `BroadcastMultiClientServer` לקוח שמתחבר ומציג את המלאי של סניף אחד, אפילו עם נתונים מזויפים, מוכיח שכל הצנרת עובדת.
4. **משתמשים ב-Git מהיום הראשון.** מאגר משותף אחד, branch אחד לכל חלק, ומיזוג ל-main לפחות פעמיים בשבוע.
5. **בונים את הלוגיקה בלי רשת קודם.** כל חלק כותב את מחלקת השירות שלו עם main קטן שבודק אותה, ורק אז מחבר אותה לשרת.
6. **מתייחסים ל-threads ברצינות.** כל נתון ששני לקוחות יכולים לגעת בו בו-זמנית צריך synchronized (הרצאה 09). הערת "שימו לב" בכל חלק אומרת בדיוק איפה.
7. **שואלים את המרצה את השאלות הפתוחות מוקדם** (הסעיף האחרון). הצ'אט תלוי בתשובות.
8. **כולם חייבים להבין את כל המערכת.** המסמך אומר שאפשר שיבחנו אתכם עליה. כל אחד צריך לדעת להסביר את ה-threads, הפרוטוקול ותור הצ'אט, לא רק את החלק שלו.
9. **כותבים Javadoc תוך כדי,** לא בלילה שלפני ההגשה.

## שווה להוסיף

המסמך לא דורש את אלה, אבל כל אחד מהם זול ומקל על הבנייה, ההדגמה או הבדיקה.

- **נתוני התחלה.** קובץ עם 3 סניפים, כ-20 מוצרים, כמה עובדים בכל סניף וכמה לקוחות, שנטען בהפעלת השרת. אף אחד לא רוצה להקליד נתונים לפני כל בדיקה.
- **הצפנת סיסמאות.** שומרים hash (למשל SHA-256), אף פעם לא את הסיסמה עצמה. זה לא בהרצאות, אז מוסיפים רק אם מישהו יודע להסביר את זה.
- **README** עם הוראות הפעלה של השרת והלקוחות, ושמות המשתמש והסיסמאות להדגמה.
- **תסריט הדגמה.** רשימה קצרה של צעדים למצגת: שני לקוחות באותו סניף, מכירה באחד, המלאי מתעדכן בשני, ואז צ'אט בין סניפים.
- **בדיקה עם כמה לקוחות.** בדיקה שמפעילה כמה לקוחות מזויפים בבת אחת על אותו מוצר, כדי להוכיח שהנעילות עובדות.
- **כיבוי נקי.** כשהשרת נעצר, שומרים נתונים ומודיעים ללקוחות. כשלקוח יוצא, השרת משחרר את החיבור ואת הצ'אט שלו.
- **פקודת help ובדיקת קלט** בכל תפריט, כדי שמקש לא נכון לא יפיל את הלקוח אף פעם.

## מפת ההרצאות

איפה כל הרצאה מופיעה בפרויקט. אפשר להשתמש בה כדי לוודא שהפרויקט מציג את מה שהקורס לימד.

| הרצאה | מה היא מלמדת | איפה משתמשים בה |
| --- | --- | --- |
| 01 Simple | Scanner, String, StringBuilder, קלט ופלט בקונסול | כל תפריטי הלקוח; בניית טקסט הדוחות (חלקים 1, 3) |
| 02 Arrays | מערכים, לולאות קלט, תפריטים עם אפשרות EXIT | לולאות תפריט ובדיקות קלט בכל החלקים |
| 03 Exceptions | try, catch, finally, מחלקות חריגה מותאמות | OutOfStockException, LoginFailedException, בלוק finally שסוגר sockets ומשחרר חיבורים (חלקים 1, 2, 4) |
| 04 Files | File, PrintWriter, Scanner על קובץ; לכל מחלקה מתודת save ובנאי שמקבל Scanner. בסיסי נתונים לא נלמדים | כל האחסון, קבצי הלוג וקבצי הדוחות (חלקים 1, 3, 5) |
| 05 Collections | Vector, Set, Map, Iterator, Collections, equals ו-hashCode | רשימות עובדים, מוצרים ולקוחות; מפות לפי מזהה (כל החלקים) |
| 06 Inheritance | דריסה, בנאים, protected, final, LocalDate ו-LocalDateTime | תת-מחלקות של Customer, תפקידי עובדים, תאריכים במכירות ובלוגים (חלקים 3, 5) |
| 07 Polymorphism | קישור דינמי, אוספים פולימורפיים, מחלקות ומתודות אבסטרקטיות | Customer אבסטרקטי עם מבצע שונה לכל סוג (דרישה 6, חלק 5) |
| 08 Design patterns | Singleton, Factory, Observer, Mediator, State, Strategy, Command, Facade ועוד | שירותים כ-Singleton, Observer לעדכונים חיים, Mediator ו-State לצ'אט, Command לנתב הבקשות (חלקים 1, 2, 5, 6) |
| 09 Threads | Thread, Runnable, מחלקות אנונימיות, synchronized, wait/notify, race conditions, deadlock, Semaphore, אוספים מסונכרנים, ExecutorService; בסדר היום מופיעים גם Lock+Condition ו-ArrayBlockingQueue | threads של הלקוח, נעילות סניף, תור הצ'אט, thread הלוגר (כל החלקים) |
| 10 Client-Server | Socket ו-ServerSocket, thread לכל לקוח, broadcast לכל הלקוחות, לקוח ששולח ומאזין בו-זמנית | השלד של כל המערכת (חלק 1) |

## ששת החלקים במבט אחד

לכל דרישה יש בעלים אחד בדיוק. ניסיתי לתת לכל חלק כמות עבודה דומה; חלק 6 (צ'אט) הוא הפיצ'ר הבודד הכי קשה, אז אין בו שום דבר אחר. הבעלים ממוספרים TeamMember#1 עד #6, ואתם מחלקים את המספרים ביניכם.

| חלק | בעלים | משלים | מה הוא בונה | צריך מ- | נותן ל- |
| --- | --- | --- | --- | --- | --- |
| 1. ליבה ורשת | TeamMember#1 | דרישה 1, אחסון, אינטגרציה | שרת, לקוח, פרוטוקול, threads, broadcast, שמירת נתונים | אף אחד (הולך ראשון) | כולם: הצנרת שכל הפיצ'רים משתמשים בה |
| 2. התחברות, אדמין והרשאות | TeamMember#2 | דרישות 2, 3, 4, 9.g | התחברות, משתמשים מחוברים, חסימת התחברות כפולה, מסך אדמין, כללי סיסמה, תפריטים לפי תפקיד | חלק 1 (פרוטוקול), חלק 3 (רשומות עובדים) | כולם: מי מחובר, הסניף והתפקיד שלו |
| 3. עובדים ודוחות | TeamMember#3 | דרישות 8, 7 | ניהול עובדים, דוחות מכירה, ייצוא ל-Notepad | חלק 4 (רשומות מכירה) | חלק 2 (עובדים שצריך ליצור להם חשבון) |
| 4. מלאי ומכירות | TeamMember#4 | דרישה 5 | מלאי סניף, חידוש מלאי, מכירה, עדכוני מלאי חיים, רשומות מכירה | חלק 1 (broadcast), חלק 5 (כללי מחיר ללקוח) | חלק 3 (מכירות לדוחות), חלק 5 (אירועי קנייה) |
| 5. לקוחות ולוגים | TeamMember#5 | דרישות 6, 10 | סוגי לקוחות ומבצעים, ניהול לקוחות, מערכת הלוגים | חלק 1 (broadcast) | חלק 4 (כללי מחיר), כולם (הלוגר) |
| 6. צ'אט | TeamMember#6 | דרישה 9 (חוץ מ-9.g) | התאמה בצ'אט, תור המתנה, התראות חזרה, הצטרפות מנהל, שמירת צ'אטים | חלק 1 (שליחת הודעות), חלק 2 (מי מחובר ופנוי) | חלק 5 (רשומות לוג של צ'אט) |

התלות שצריך לשים לב אליה: כמעט כולם מחכים לפרוטוקול של חלק 1 ולנתוני ההתחברות של חלק 2. לכן שני אלה חייבים לפרסם את הממשקים שלהם (עם stubs) בשבוע 1, כדי שהאחרים יוכלו לכתוב מולם מיד.

## חוזים משותפים לשבוע 1

כל הצוות מסכים על אלה בפגישה אחת, TeamMember#1 עושה להם commit, ואז כולם בונים במקביל. תחשבו עליהם כעל צורת התקע: ברגע שהתקע קבוע, כל אחד יכול לבנות את המכשיר שלו.

**הגרסה המדויקת והמחייבת של כל חוזה כאן (מחלקות, חתימות מתודות, פקודות, פורמטי קבצים) נמצאת בסעיף ה-API של הצוות שאחריו. זה ה-API שלנו: כל חבר צוות חייב לעמוד בו, ושינוי שלו דורש הסכמה של כל הצוות.**

**1. חבילות קוד.** package אחד לכל תחום, כדי שאנשים כמעט לא יערכו את אותם קבצים:

```
store.common            shared entities, enums, Protocol constants (changes need team OK)
store.part_1_server     Server, ClientHandler, RequestRouter, storage   (Part 1)
store.part_1_client     ClientMain, menus, listener thread              (Part 1 + each part adds its menu)
store.part_2_auth       login, sessions, admin                          (Part 2)
store.part_3_employees  employees + reports                             (Part 3)
store.part_4_inventory  stock + sales                                   (Part 4)
store.part_5_customers  customers + logging                             (Part 5)
store.part_6_chat       chat                                            (Part 6)
```

**2. פורמט ההודעות: שורת טקסט אחת לכל הודעה.** זה בדיוק מה שהרצאה 10 עושה: הלקוח שולח עם PrintStream.println והשרת קורא עם readLine. אנחנו מוסיפים מילת פקודה ושדות שמופרדים בתו |

```
client -> server   SELL|SKU-104|2|318765432        (product, quantity, customer ID; the branch comes from the login)
server -> client   OK|Sold 2 x Blue shirt, total 170.0
server -> client   ERROR|Only 1 left in stock
server -> client   PUSH|STOCK|SKU-104|7          (sent without being asked)
server -> client   PUSH|CALLBACK|12|Dana|1    (Dana from branch 1 tried to chat with you)
```

שומרים את כל מילות הפקודה כקבועים במחלקת Protocol אחת, ומפצלים שורה עם:

```java
line.split("\\|")
```

כל חלק מוסיף את הפקודות שלו. בסדר היום של הרצאה 10 מוזכרת גם שליחת אובייקטים שלמים; שורות טקסט פשוטות יותר לדיבאג, אז התוכנית משתמשת בהן (החלטת צוות, לא כלל של הקורס).

**3. פורמטי קבצים.** האחסון הוא קבצי טקסט פשוטים, כמו בהרצאה 04 (בסיסי נתונים לא נלמדים). לכל ישות יש את שתי המתודות מאותה הרצאה: save שמקבלת PrintWriter וכותבת שורה אחת, ובנאי שמקבל Scanner וקורא אותה באותו סדר. קובץ אחד לכל סוג ישות, למשל קובץ הלקוחות:

```
customers.txt
318765432,Dana Levi,0521234567,VIP
204551987,Avi Cohen,0549876543,NEW
```

**4. ישויות.** מחלקות משותפות ב-store.common, לכל אחת בעלים אחד:

```
Branch, Product            -> Part 4
Employee, Role             -> Part 3
UserAccount                -> Part 2
Customer + subclasses      -> Part 5
Sale                       -> Part 4
ChatMessage                -> Part 6
LogEntry, LogType          -> Part 5
```

כל אחת דורסת equals ו-hashCode לפי המזהה שלה, כדי ש-Vector.contains ומפות יעבדו (הרצאה 05).

**5. מחלקות שירות.** כל שירות הוא Singleton (הרצאה 08): בנאי פרטי ומתודה סטטית getInstance, כך שכל השרת חולק מלאי אחד, רשימת לקוחות אחת וכו'. כל חלק מפרסם את המתודות הציבוריות שלו עם גוף מזויף בשבוע 1, כדי שאחרים יוכלו לקרוא להן מיד. לדוגמה:

```java
public class InventoryService {
    private static InventoryService instance;
    private InventoryService() { }

    public static synchronized InventoryService getInstance() {
        if (instance == null) instance = new InventoryService();
        return instance;
    }

    public Vector<StockItem> getStock(int branchId) { ... }
    public Sale sell(int branchId, String sku, int qty, String customerId, Employee seller) throws OutOfStockException, NotFoundException { ... }
    public void restock(int branchId, String sku, int qty) throws NotFoundException, InvalidInputException { ... }
    // full list: see Team API, Services
}
```

**6. כללי הבית.** Javadoc על כל מחלקה ומתודה ציבורית. כל רשימה או מפה ששני threads יכולים לגעת בה משמשת רק בתוך synchronized (הרצאה 09). כל דבר שלא מההרצאות מסומן בהערה ומוסבר לצוות.

## ה-API של הצוות (מחייב)

> **זה ה-API שלנו. כל חבר צוות חייב לעמוד בו בדיוק: אותם שמות מחלקות, חתימות מתודות, מילות פקודה, סדר שדות ופורמטי קבצים. אם צריך לשנות בו משהו, מדברים קודם עם שאר הצוות, מסכימים על השינוי ביחד, ומעדכנים את הסעיף הזה לפני שכותבים את הקוד.**

הסעיף הזה הוא מה שמאפשר לכל אחד לעבוד לבד. כל מקום שבו חלק אחד משתמש בחלק אחר עובר דרך המחלקות, המתודות, ההודעות והקבצים שמוגדרים כאן. עד שהחלק האמיתי קיים, קוראים ל-stub שלו (גרסה מזויפת), שיש לו בדיוק אותן חתימות. כשהחלק האמיתי מוכן, הוא מחליף את ה-stub ושום דבר בקוד שלכם לא משתנה.

שני כללים גורמים לזה לעבוד:

1. **קוראים רק למה שמופיע כאן.** אם לחלק אחר יש מתודה ציבורית שלא מופיעה בסעיף הזה, לא משתמשים בה; היא עלולה להשתנות.
2. **אף פעם לא משנים חתימה שמופיעה כאן לבד.** להוסיף מתודה פרטית חדשה בתוך החלק שלכם זה בסדר. כל שינוי במה שמופיע למטה דורש את הצוות.

### ישויות משותפות

כולן ב-package הבא:

```
store.common
```

לכל ישות יש בנאי עם כל השדות שלה בסדר הזה, getter לכל שדה, equals ו-hashCode לפי המזהה, מתודת save שמקבלת PrintWriter ובנאי שמקבל Scanner (הרצאה 04). הבעלים כותב את המחלקה בשבוע 1; כל השאר רק משתמשים בה.

| מחלקה | שדות, לפי סדר הבנאי | מתודות נוספות | בעלים |
| --- | --- | --- | --- |
| `Branch` | `int id, String name` |  | TeamMember#4 |
| `Product` | `String sku, String name, String category, double price` |  | TeamMember#4 |
| `StockItem` | `Product product, int quantity` |  | TeamMember#4 |
| `SaleItem` | `Product product, int quantity, double unitPrice` | `double getTotal()` | TeamMember#4 |
| `Sale` | `int saleId, LocalDateTime time, int branchId, int employeeNumber, String customerId, Vector<SaleItem> items` | `double getTotal()` | TeamMember#4 |
| `Role` (enum) | `SHIFT_MANAGER, CASHIER, SELLER` |  | TeamMember#3 |
| `Employee` | `String id, String fullName, String phone, String bankAccount, int branchId, int employeeNumber, Role role` |  | TeamMember#3 |
| `UserAccount` | `String username, String password, int employeeNumber, boolean admin` |  | TeamMember#2 |
| `Customer` (אבסטרקטית) | `String id, String fullName, String phone` | `abstract double calculatePrice(double base)`, `abstract String getType()` שמחזירה `NEW`, `RETURNING` או `VIP` | TeamMember#5 |
| `NewCustomer`, `ReturningCustomer`, `VipCustomer` | כמו `Customer` |  | TeamMember#5 |
| `LogType` (enum) | `LOGIN, EMPLOYEE, CUSTOMER, SALE, CHAT` |  | TeamMember#5 |
| `ChatMessage` | `String fromName, String text, LocalDateTime time` |  | TeamMember#6 |

### חריגות משותפות (הרצאה 03)

כל החריגות יורשות ממחלקת בסיס אחת, כך שהשרת יכול לתפוס את כולן במקום אחד ולשלוח את ההודעה ללקוח:

```java
public class StoreException extends Exception {
    public StoreException(String message) { super(message); }
}
public class LoginFailedException      extends StoreException { ... }  // TeamMember#2
public class PermissionDeniedException extends StoreException { ... }  // TeamMember#2
public class NotFoundException         extends StoreException { ... }  // TeamMember#1
public class InvalidInputException     extends StoreException { ... }  // TeamMember#1
public class OutOfStockException       extends StoreException { ... }  // TeamMember#4
```

ההודעה של כל חריגה חייבת להיות משפט מלא שמשתמש יכול לקרוא, כי הלקוח מדפיס אותה כמו שהיא.

### תשתית השרת (TeamMember#1)

**זה ה-API שלנו. עומדים בו בדיוק; כל שינוי דורש קודם הסכמה של הצוות.**

כל חלק מתחבר לשרת באותה דרך: הוא כותב CommandHandler אחד לכל מילת פקודה ורושם אותו בנתב (תבנית Command, הרצאה 08). חלק 1 עושה את כל השאר: קריאת שורות, פיצול שדות, תפיסת חריגות ושליחת התשובה.

```java
// store.part_1_server
public interface CommandHandler {
    /** fields[0] is the command word. Return the reply text WITHOUT "OK|";
     *  throw a StoreException to send "ERROR|" + its message. */
    String handle(ClientHandler client, String[] fields) throws StoreException;
}

public class RequestRouter {                       // Singleton
    public static RequestRouter getInstance();
    public void register(String command, CommandHandler handler);
}

public class ClientHandler implements Runnable {
    public Employee getEmployee();                 // null until login
    public String getRemoteHost();                 // this client's IP address, for direct chat (TeamMember#6)
    public void setEmployee(Employee e);           // called only by TeamMember#2's login
    public boolean isAdmin();
    public void setAdmin(boolean admin);           // called only by TeamMember#2's login
    public synchronized void send(String line);    // sends one line to this client
}

public class Server {
    public static void sendToBranch(int branchId, String line);
    public static void sendToAll(String line);
}

public interface Persistable {                     // every service that owns a file
    void load();                                    // called once on server start
    void save();                                    // called after changes and on shutdown
}
```

לכל חלק יש מתודת התקנה אחת שרושמת את ה-handlers שלו, וחלק 1 קורא לכל השש בהפעלה:

```
AuthModule.registerAll()
EmployeeModule.registerAll()
InventoryModule.registerAll()
CustomerModule.registerAll()
ChatModule.registerAll()
ReportModule.registerAll()
```

### תשתית הלקוח (TeamMember#1)

**זה ה-API שלנו. עומדים בו בדיוק; כל שינוי דורש קודם הסכמה של הצוות.**

כל חלק מוסיף את התפריט שלו ללקוח בלי לגעת בקוד של אף אחד אחר:

```java
// store.part_1_client
public class ClientConnection {                    // Singleton
    public static ClientConnection getInstance();
    /** Sends one line and waits for the reply. Returns the text after "OK|".
     *  Throws StoreException with the server's message on "ERROR|". */
    public String request(String line) throws StoreException;
    /** Observer pattern: called on the listener thread for every "PUSH|<type>|..." line. */
    public void addPushListener(String type, PushListener listener);
}

public interface PushListener {
    void onPush(String[] fields);                  // fields[0] = "PUSH", fields[1] = type
}

public interface MenuSection {
    String getTitle();                             // shown in the main menu
    boolean isAllowed(Role role, boolean admin);   // hide it from users who may not use it
    void run(Scanner in);                          // the section's own sub-menu loop
}

public class ClientMain {
    public static void registerMenu(MenuSection section);
    public static Employee getCurrentUser();        // set after login
}
```

### שירותים (אחד לכל חלק)

**זה ה-API שלנו. עומדים בו בדיוק; כל שינוי דורש קודם הסכמה של הצוות.**

כל שירות הוא Singleton עם getInstance, וכל מתודה ציבורית שנוגעת בנתונים משותפים היא synchronized או נועלת בפנים (הרצאה 09). אלה המתודות היחידות שחלקים אחרים רשאים לקרוא להן.

```java
// TeamMember#2: store.part_2_auth
public class SessionManager {
    public synchronized boolean isOnline(int employeeNumber);
    public synchronized Vector<Employee> getOnlineInBranch(int branchId);
    public synchronized ClientHandler getHandler(int employeeNumber);   // null if offline
}
public class Permissions {
    /** Throws if the logged-in user's role is not in the list. */
    public static void requireRole(ClientHandler c, Role... allowed) throws PermissionDeniedException;
    public static void requireAdmin(ClientHandler c) throws PermissionDeniedException;
    public static void requireLogin(ClientHandler c) throws PermissionDeniedException;
}

// TeamMember#3: store.part_3_employees
public class EmployeeService implements Persistable {
    public synchronized Employee findByNumber(int employeeNumber) throws NotFoundException;
    public synchronized Vector<Employee> getByBranch(int branchId);
    public synchronized void add(Employee e) throws InvalidInputException;
    public synchronized void update(Employee e) throws NotFoundException, InvalidInputException;
    public synchronized void remove(int employeeNumber) throws NotFoundException;
}

// TeamMember#4: store.part_4_inventory
public class InventoryService implements Persistable {
    public Vector<StockItem> getStock(int branchId);
    public Product findProduct(String sku) throws NotFoundException;
    public Vector<Product> getAllProducts();
    public Vector<Branch> getAllBranches();
    public Sale sell(int branchId, String sku, int quantity, String customerId, Employee seller)
            throws OutOfStockException, NotFoundException;
    public void restock(int branchId, String sku, int quantity) throws NotFoundException, InvalidInputException;
    /** A copy, safe to loop over while sales continue. */
    public Vector<Sale> getSalesCopy();
}

// TeamMember#5: store.part_5_customers
public class CustomerService implements Persistable {
    public synchronized Customer findById(String id) throws NotFoundException;
    public synchronized Vector<Customer> getAll();
    public synchronized void add(Customer c) throws InvalidInputException;   // rejects a duplicate ID
    public synchronized void update(Customer c) throws NotFoundException;
    /** Called by InventoryService after each sale; may upgrade the customer's type. */
    public synchronized void recordPurchase(String customerId, double total) throws NotFoundException;
}
public class CustomerFactory {
    public static Customer create(String type, String id, String fullName, String phone)
            throws InvalidInputException;           // type = NEW | RETURNING | VIP
}
public class Logger {
    public void log(LogType type, String text);    // never blocks, never throws
    public void saveChat(String chatId, Vector<ChatMessage> messages);
}

// TeamMember#6: store.part_6_chat
public class ChatMediator {
    /** Called by TeamMember#2 right after a login and right before a logout or disconnect. */
    public synchronized void userOnline(Employee e);
    public synchronized void userOffline(Employee e);
}

// TeamMember#3: store.part_3_employees (reports)
public class ReportService {
    public String salesByBranch();                               // the report as text
    public String salesByProducts(Vector<String> skus);
    public String salesByCategories(Vector<String> categories);
    public String dailyReport(int branchId, LocalDate date);
}
```

### פקודות הפרוטוקול

**זה ה-API שלנו. עומדים בו בדיוק; כל שינוי דורש קודם הסכמה של הצוות.**

כללי פורמט לכל שורה:

- השדות מופרדים בתו `|`. רשימה בתוך שדה אחד: רשומות מופרדות בתו `;`, וערכים בתוך רשומה בתו `,`.
- טקסט שמשתמש הקליד לא יכול להכיל את התווים `|`, `;` או `,`. הלקוח מחליף אותם ברווח לפני השליחה.
- דוח או כל טקסט של כמה שורות נשלח כשדה אחד, עם השורות מחוברות ב-`;`. הלקוח מפצל אותן בחזרה.
- תאריכים בפורמט `yyyy-MM-dd`, זמנים בפורמט `yyyy-MM-ddTHH:mm` (ה-toString של LocalDate ו-LocalDateTime, הרצאה 06).
- הסניף והמשתמש תמיד מגיעים מהחיבור המחובר בשרת, אף פעם לא מהלקוח.

| פקודה (מהלקוח לשרת) | תשובה אחרי `OK\|` | מי רשאי להשתמש | בעלים |
| --- | --- | --- | --- |
| `LOGIN\|username\|password` | `employeeNumber\|fullName\|branchId\|role\|admin` | כולם | TeamMember#2 |
| `LOGOUT` | `bye` | מחובר | TeamMember#2 |
| `USER_ADD\|username\|password\|employeeNumber\|admin` | `created` | אדמין | TeamMember#2 |
| `POLICY_SET\|minLength\|needDigit\|needLetter` | `saved` | אדמין | TeamMember#2 |
| `EMP_ADD\|id\|fullName\|phone\|bankAccount\|branchId\|employeeNumber\|role` | `created` | אדמין, מנהל משמרת | TeamMember#3 |
| `EMP_UPDATE\|id\|fullName\|phone\|bankAccount\|branchId\|employeeNumber\|role` | `updated` | אדמין, מנהל משמרת | TeamMember#3 |
| `EMP_REMOVE\|employeeNumber` | `removed` | אדמין | TeamMember#3 |
| `EMP_LIST\|branchId` | `employeeNumber,fullName,role;...` | מחובר | TeamMember#3 |
| `STOCK_LIST` | `sku,name,category,price,quantity;...` | מחובר | TeamMember#4 |
| `SELL\|sku\|quantity\|customerId` | `saleId\|total` | קופאי, מוכר, מנהל משמרת | TeamMember#4 |
| `RESTOCK\|sku\|quantity` | `newQuantity` | מנהל משמרת | TeamMember#4 |
| `CUST_ADD\|id\|fullName\|phone\|type` | `created` | מחובר | TeamMember#5 |
| `CUST_UPDATE\|id\|fullName\|phone\|type` | `updated` | מחובר | TeamMember#5 |
| `CUST_LIST` | `id,fullName,phone,type;...` | מחובר | TeamMember#5 |
| `REPORT_BRANCH` | טקסט הדוח | מנהל משמרת, אדמין | TeamMember#3 |
| `REPORT_PRODUCTS\|sku,sku,...` | טקסט הדוח | מנהל משמרת, אדמין | TeamMember#3 |
| `REPORT_CATEGORIES\|cat,cat,...` | טקסט הדוח | מנהל משמרת, אדמין | TeamMember#3 |
| `REPORT_DAILY\|branchId\|date` | טקסט הדוח | מנהל משמרת, אדמין | TeamMember#3 |
| `CHAT_READY\|port` | נשלח פעם אחת אחרי ההתחברות: הפורט של ה-ServerSocket של הצ'אט בעמדה. תשובה: `ready` | מחובר | TeamMember#6 |
| `CHAT_REQUEST\|targetBranchId` | `CONNECTED\|chatId\|host\|port\|withName\|withBranchId` או `QUEUED` | מחובר | TeamMember#6 |
| `CHAT_LEAVE\|chatId` | `left` (אתה שוב פנוי) | משתתף בצ'אט | TeamMember#6 |
| `CHAT_LIST` | `chatId,name1,name2;...` (צ'אטים פתוחים בסניף שלי) | מנהל משמרת | TeamMember#6 |
| `CHAT_JOIN\|chatId` | `host\|port` (לאן להתחבר כדי להצטרף) | מנהל משמרת | TeamMember#6 |
| `CHAT_CALLBACK\|employeeNumber` | כמו `CHAT_REQUEST` | מחובר | TeamMember#6 |
| `CHAT_SAVE\|chatId\|time,fromName,text;...` | `saved` | משתתף בצ'אט | TeamMember#6 |

תשובת שגיאה היא תמיד בפורמט הבא, וחלק 1 שולח אותה מתוך ה-StoreException:

```
ERROR|<readable message>
```

| הודעת דחיפה (מהשרת ללקוח, בלי בקשה) | משמעות | נשלחת ל- | בעלים |
| --- | --- | --- | --- |
| `PUSH\|STOCK\|sku\|newQuantity` | המלאי השתנה | כל מי שבאותו סניף | TeamMember#4 |
| `PUSH\|CUSTOMER\|id,fullName,phone,type` | לקוח נוסף או שונה | כולם | TeamMember#5 |
| `PUSH\|CHAT_START\|chatId\|withName\|withBranchId` | נפתח לך צ'אט; הצד השני יתחבר לפורט הצ'אט שלך | העובד שנבחר | TeamMember#6 |
| `PUSH\|CALLBACK\|employeeNumber\|fullName\|branchId` | מישהו ניסה להשיג אותך | העובד שהתפנה | TeamMember#6 |
| `PUSH\|INFO\|text` | כל הודעה להצגה | לקוח אחד | כל חלק |

**טקסט הצ'אט לא עובר דרך השרת** (הוחלט ב-3.12.2026). לפי המסמך, בסוף החיבור אין קשר לשרת, אבל הוא יודע שהמשתמשים X ו-Y עסוקים. לכן השרת רק מתאים בין אנשים, מחזיק את תור ההמתנה ויודע מי עסוק. כל עמדה פותחת `ServerSocket` קטן לצ'אט אחרי ההתחברות ומדווחת את הפורט שלו עם `CHAT_READY`. כשנמצאה התאמה, המבקש מתחבר ישירות ל-host ול-port של העמדה השנייה, ומנהל משמרת שמצטרף מתחבר באותה דרך. השורות שעוברות בין שתי עמדות שייכות ל-TeamMember#6 בלבד, אז אף חלק אחר לא צריך אותן.

### קבצי נתונים

**זה ה-API שלנו. עומדים בו בדיוק; כל שינוי דורש קודם הסכמה של הצוות.**

כל הקבצים נמצאים בתיקיית data ליד השרת. רשומה אחת בכל שורה, ערכים מופרדים בפסיק, לפי הסדר שלמטה. רק הבעלים קורא או כותב קובץ; כל השאר עוברים דרך השירות של הבעלים.

| קובץ | שורה אחת מכילה | בעלים |
| --- | --- | --- |
| `branches.txt` | `id,name` | TeamMember#4 |
| `products.txt` | `sku,name,category,price` | TeamMember#4 |
| `stock.txt` | `branchId,sku,quantity` | TeamMember#4 |
| `sales.txt` | `saleId,time,branchId,employeeNumber,customerId,sku,quantity,unitPrice` (שורה לכל פריט במכירה) | TeamMember#4 |
| `employees.txt` | `id,fullName,phone,bankAccount,branchId,employeeNumber,role` | TeamMember#3 |
| `users.txt` | `username,password,employeeNumber,admin` | TeamMember#2 |
| `policy.txt` | `minLength,needDigit,needLetter` | TeamMember#2 |
| `customers.txt` | `id,fullName,phone,type` | TeamMember#5 |
| `logs/<LogType>.log` | `time,text` | TeamMember#5 |
| `chats/<chatId>.txt` | `time,fromName,text` | TeamMember#5 (נכתב עבור TeamMember#6) |

נתוני ההתחלה שכולם בודקים איתם (3 סניפים, כ-20 מוצרים, 2 עד 3 עובדים בכל סניף עם משתמש לכל אחד, 5 לקוחות) נכנסים ל-commit בשבוע 1 על ידי בעלי הקבצים, כך שהבדיקות של כולם משתמשות באותם מזהים.

### עבודה עם stubs לפני שהחלקים האחרים קיימים

**זה ה-API שלנו. עומדים בו בדיוק; כל שינוי דורש קודם הסכמה של הצוות.**

עד סוף שבוע 1, כל בעלים עושה commit למחלקות שלו מהסעיף הזה, עם החתימות המדויקות שלמעלה וגוף מזויף שמחזיר נתוני דוגמה קבועים. stub לא זורק חריגה אלא אם החתימה שלו דורשת, והוא לא צריך שום דבר מחלק אחר. למשל, ה-commit הראשון של TeamMember#5:

```java
/** STUB: returns fixed data until the real version is merged. Signatures are final. */
public class CustomerService implements Persistable {
    private static CustomerService instance;
    private CustomerService() { }
    public static synchronized CustomerService getInstance() {
        if (instance == null) instance = new CustomerService();
        return instance;
    }

    public synchronized Customer findById(String id) throws NotFoundException {
        return new NewCustomer(id, "Test Customer", "0500000000");
    }
    public synchronized Vector<Customer> getAll() { return new Vector<>(); }
    public synchronized void add(Customer c) throws InvalidInputException { }
    public synchronized void update(Customer c) throws NotFoundException { }
    public synchronized void recordPurchase(String customerId, double total) throws NotFoundException { }
    public void load() { }
    public void save() { }
}
```

עכשיו TeamMember#4 יכול לסיים את המכירה בלי לחכות: המכירה קוראת ל-findById ול-calculatePrice, וה-stub עונה. כשה-CustomerService האמיתי ממוזג, הוא מחליף את קובץ ה-stub והקוד של TeamMember#4 לא משתנה בכלל.

### איך החלקים מתחברים בסוף

1. כל חבר ממזג את המחלקות האמיתיות שלו מעל ה-stubs שלו, ב-package שלו. אף אחד לא עורך את ה-package של חבר אחר.
2. מחלקת Server של חלק 1 קוראת לשש מתודות registerAll ול-load של כל שירות שמממש Persistable. הלקוח קורא לרישום התפריט של כל חלק.
3. מריצים את ההדגמה מקצה לקצה. אם משהו לא מתאים, התיקון הוא בצד ששבר את ה-API הזה, לא בקיצור דרך חדש בין שני חלקים.

### שינוי ה-API

אם מגלים שצריך מתודה חדשה, שדה חדש או פקודה חדשה:

1. מספרים לצוות (בקבוצה או בפגישה) מה רוצים לשנות ולמה, לפני שכותבים קוד שתלוי בזה.
2. מסכימים על זה יחד, עם הבעלים של אותו חלק.
3. מעדכנים קודם את הסעיף הזה במסמך, אחר כך הבעלים מעדכן את ה-stub באותו יום, ואז כולם כותבים מולו.

## חלק 1: ליבת השרת, הלקוח והרשת (TeamMember#1)

מה החלק משלים: דרישה 1, שמירת הנתונים, וחיבור כל החלקים יחד.

> **ה-API של החלק הזה. זה ה-API שלנו. עומדים בו בדיוק; כל שינוי דורש קודם הסכמה של הצוות.**
>
> מספק: `CommandHandler`, `RequestRouter`, `ClientHandler`, `Server.sendToBranch` / `sendToAll`, `Persistable`, `ClientConnection`, `PushListener`, `MenuSection`, `ClientMain`, `NotFoundException`, `InvalidInputException`.
>
> משתמש ב: `registerAll()` של כל חלק, ובשירותים שמממשים `Persistable`.
>
> עבודה עצמאית: בודקים הכול עם פקודה מזויפת `PING`.

הרצאות ללמוד: 10, 09, 04, 08.

סדר העבודה:

1. מתחילים מהדוגמה BroadcastMultiClientServer מהרצאה 10 (פורט 7000, ‏`new Thread(new Runnable(){...})`).
2. הופכים את SocketData ל-ClientHandler שזוכר את העובד ואת הסניף שלו.
3. קבועי פרוטוקול ו-RequestRouter (תבנית Command, כמו דוגמת המחשבון).
4. בלקוח: חוט האזנה. שורות שמתחילות ב-PUSH| מודפסות מיד; תשובות רגילות עוברים דרך ArrayBlockingQueue או wait/notify.
5. ‏sendToBranch ו-sendToAll הם תבנית Observer.
6. ‏DataStore טוען ושומר קבצי ‎.txt‎, כולל נתוני התחלה.
7. מחברים את כולם ל-main החל משבוע 3.

דוגמה:

```java
static Vector<ClientHandler> allConnections = new Vector<>();

public static void sendToBranch(int branchId, String line) {
    synchronized (allConnections) {
        for (ClientHandler ch : allConnections) {
            if (ch.getBranchId() == branchId) {
                ch.send(line);
            }
        }
    }
}
```

לשים לב: לסמן את send()‎ כ-synchronized; להסיר את ה-handler מהרשימה בתוך finally (הרצאה 03).

מתי זה גמור: שני לקוחות מתחברים, כל אחד מקבל תשובות, והודעת push מגיעה ללקוח השני גם כשהוא יושב בתוך תפריט.

## חלק 2: התחברות, מנהל מערכת והרשאות (TeamMember#2)

מה החלק משלים: דרישות 2, 3, 4 ו-9.g.

> **ה-API של החלק הזה. זה ה-API שלנו. עומדים בו בדיוק; כל שינוי דורש קודם הסכמה של הצוות.**
>
> מספק: `UserAccount`, `SessionManager`, `Permissions`, `LoginFailedException`, `PermissionDeniedException`, הפקודות `LOGIN`, `LOGOUT`, `USER_ADD`, `POLICY_SET`, והקבצים `users.txt` ו-`policy.txt`.
>
> משתמש ב: `EmployeeService.findByNumber` (#3), `ChatMediator.userOnline` / `userOffline` (#6), `Logger.log` (#5), והתשתית של חלק 1.

הרצאות ללמוד: 01, 03, 05, 09, 08.

סדר העבודה:

1. מחלקת UserAccount עם save ובנאי שמקבל Scanner, עבור users.txt.
2. מחלקת PasswordPolicy: לפחות 8 תווים, ספרה ואות (charAt ו-Character.isDigit). בודקים עם main.
3. מחלקת SessionManager כ-Singleton, עם HashMap בתוך מתודות synchronized.
4. התחברות שזורקת LoginFailedException.
5. תפריט מנהל המערכת.
6. תפריטים לפי תפקיד, ובנוסף בדיקה בצד השרת (תבנית Proxy).
7. בדיקת "מי מחובר" עבור חלק 6.

דוגמה:

```java
private final HashMap<String, ClientHandler> active = new HashMap<>();
public synchronized void login(String user, ClientHandler handler) throws LoginFailedException {
    if (active.containsKey(user)) {
        throw new LoginFailedException("User " + user + " is already connected from another computer");
    }
    active.put(user, handler);
}
public synchronized void logout(String user) { active.remove(user); }
```

לשים לב: לקרוא ל-logout בתוך finally; הצפנת סיסמאות (hashing) לא נלמדה בהרצאות.

מתי זה גמור: התחברות שנייה של אותו משתמש נדחית, סיסמה חלשה נדחית, והתפריט של קופאי שונה מהתפריט של מנהל משמרת.

## חלק 3: עובדים ודוחות (TeamMember#3)

מה החלק משלים: דרישות 8 ו-7.

> **ה-API של החלק הזה. זה ה-API שלנו. עומדים בו בדיוק; כל שינוי דורש קודם הסכמה של הצוות.**
>
> מספק: `Employee`, `Role`, `EmployeeService`, `ReportService`, פקודות `EMP_*` ו-`REPORT_*`, והקובץ `employees.txt`.
>
> משתמש ב: `InventoryService.getSalesCopy` / `getAllProducts` / `getAllBranches` (#4), `Permissions` (#2), `Logger.log` (#5), והתשתית של חלק 1.

הרצאות ללמוד: 06, 05, 01, 04, 08 (Template).

סדר העבודה:

1. שדות העובד. אם תפקידים מתנהגים אחרת, מחלקות יורשות כמו בהרצאה 06; אחרת enum בשם Role.
2. מחלקת EmployeeService כ-Singleton עם Vector וקובץ employees.txt, כולל בדיקות קלט (ת"ז 9 ספרות, טלפון 10 ספרות).
3. תפריט עובדים (מתאמים את ההרשאות עם #2).
4. מתחילים את הדוחות עם רשימת מכירות מזויפת של #4: ארבעה דוחות.
5. תבנית Template: מחלקה מופשטת Report שבה generate()‎ קוראת ל-header, body ו-footer.
6. בונים את הטקסט עם StringBuilder, כותבים עם PrintWriter, ואז פותחים ב-Notepad.
7. ההערה על פרטיות העובדים.

דוגמה 1, סכום מכירות לפי קטגוריה:

```java
HashMap<String, Double> byCategory = new HashMap<>();
for (Sale sale : sales) {
    for (SaleItem item : sale.getItems()) {
        String cat = item.getProduct().getCategory();
        double sumSoFar = byCategory.getOrDefault(cat, 0.0);
        byCategory.put(cat, sumSoFar + item.getTotal());
    }
}
```

דוגמה 2, שמירת הדוח ופתיחה ב-Notepad:

```java
File file = new File("reports/daily-branch1-2026-12-03.txt");
PrintWriter out = new PrintWriter(file);
out.print(reportText);
out.close();                                          // lecture 04: data is saved only after close
new ProcessBuilder("notepad.exe", file.getPath()).start();
```

פתיחת Notepad מתוך הקוד לא נלמדה בהרצאות, והיא עובדת רק ב-Windows.

לשים לב: לבקש מ-#4 עותק של רשימת המכירות שנוצר בתוך synchronized.

מתי זה גמור: עובד שנוסף רואים אותו גם מלקוח אחר, וארבעת הדוחות נפתחים ב-Notepad עם מספרים נכונים.

## חלק 4: מלאי ומכירות (TeamMember#4)

מה החלק משלים: דרישה 5, ורישום המכירות.

> **ה-API של החלק הזה. זה ה-API שלנו. עומדים בו בדיוק; כל שינוי דורש קודם הסכמה של הצוות.**
>
> מספק: `Branch`, `Product`, `StockItem`, `Sale`, `SaleItem`, `InventoryService`, `OutOfStockException`, הפקודות `STOCK_LIST`, `SELL`, `RESTOCK`, ההודעה `PUSH|STOCK`, והקבצים `branches.txt`, `products.txt`, `stock.txt`, `sales.txt`.
>
> משתמש ב: `CustomerService.findById` ו-`recordPurchase`, `Customer.calculatePrice`, `Logger.log` (#5), `Permissions` (#2), והתשתית של חלק 1.

הרצאות ללמוד: 09, 03, 05, 04.

סדר העבודה:

1. מחלקות הישויות עם save ובנאי שמקבל Scanner, ונתוני התחלה.
2. מחלקת InventoryService כ-Singleton: getStock, restock, sell. בודקים עם main.
3. מחלקות Sale ו-SaleItem עם LocalDateTime. בשבוע 1 נותנים ל-#3 מתודת getSales() מזויפת.
4. תמחור דרך customer.calculatePrice (פולימורפיזם; stub עד שהגרסה של #5 מוכנה).
5. מנעול אחד לכל סניף.
6. שליחת "PUSH|STOCK|..." עם sendToBranch.
7. רישום ללוג דרך ה-Logger של #5.

דוגמה:

```java
public Sale sell(int branchId, String sku, int qty, String customerId, Employee seller)
        throws OutOfStockException, NotFoundException {
    BranchStock stock = getBranchStock(branchId);
    synchronized (stock) {
        int have = stock.getQuantity(sku);
        if (have < qty) {
            throw new OutOfStockException(sku, have);   // custom exception, lecture 03
        }
        stock.setQuantity(sku, have - qty);
    }
    Sale sale = createSale(branchId, sku, qty, customerId, seller)   // prices via CustomerService.findById(customerId).calculatePrice(...);
    Server.sendToBranch(branchId, "PUSH|STOCK|" + sku + "|" + stock.getQuantity(sku));
    return sale;
}
```

לשים לב: לא שולחים הודעות רשת בזמן שמחזיקים את המנעול.

מתי זה גמור: לקוחות באותו סניף רואים מכירה מיד, סניפים אחרים לא רואים אותה, ו-10 חוטים (Thread) עם join אף פעם לא מורידים את המלאי מתחת לאפס.

## חלק 5: לקוחות ולוגים (TeamMember#5)

מה החלק משלים: דרישות 6 ו-10.

> **ה-API של החלק הזה. זה ה-API שלנו. עומדים בו בדיוק; כל שינוי דורש קודם הסכמה של הצוות.**
>
> מספק: `Customer` ושלוש תת-המחלקות שלו, `CustomerFactory`, `CustomerService`, `LogType`, `Logger`, פקודות `CUST_*`, ההודעה `PUSH|CUSTOMER`, הקובץ `customers.txt`, והתיקיות `logs/` ו-`chats/`.
>
> משתמש ב: `Permissions` (#2), והתשתית של חלק 1.
>
> חשוב: מעלים את ה-stubs של `Logger` ושל `CustomerService` ראשונים, אם אפשר כבר ביום הראשון.

הרצאות ללמוד: 07, 06, 08 (Factory Method, Singleton, Strategy), 09 (wait/notify), 04.

סדר העבודה:

1. מחלקה מופשטת Customer עם calculatePrice, ושלוש תת-מחלקות בתוך Vector\<Customer> אחד.
2. מבצעים זמניים: לקוח חדש 5% בקנייה הראשונה, לקוח חוזר 10%, VIP 15%.
3. מחלקת CustomerFactory.
4. מחלקת CustomerService כ-Singleton עם HashMap בתוך מתודות synchronized, ואפשרות לשדרג סוג לקוח.
5. שליחת "PUSH|CUSTOMER|..." עם sendToAll.
6. מחלקת Logger כ-Singleton: LogType (EMPLOYEE, CUSTOMER, SALE, CHAT), LogEntry, וחוט רקע שכותב עם PrintWriter.
7. שמירת טקסט השיחות עבור #6.

דוגמה 1, סוג לקוח:

```java
public class VipCustomer extends Customer {
    public VipCustomer(String id, String name, String phone) {
        super(id, name, phone);           // constructor chaining, lecture 06
    }
    @Override
    public double calculatePrice(double base) {
        return base * 0.85;               // placeholder deal until the lecturer confirms
    }
}
```

דוגמה 2, הלוגר עם חוט רקע:

```java
private final ArrayBlockingQueue<LogEntry> queue = new ArrayBlockingQueue<>(1000);
public void log(LogType type, String text) {
    queue.offer(new LogEntry(type, text, LocalDateTime.now()));
}
// started once with: new Thread(new Runnable() { public void run() { writerLoop(); } }).start();
private void writerLoop() {
    while (true) {
        try {
            LogEntry e = queue.take();    // waits until there is something to write
            appendToFile(e);
        } catch (InterruptedException ex) {
            return;                       // stop when the server shuts down (lecture 09: interrupt)
        }
    }
}
```

לשים לב: מספר לקוח כפול. הבדיקה וה-put חייבים להיות בתוך אותה מתודת synchronized.

מתי זה גמור: כל סוג לקוח מקבל מחיר אחר, לקוח חדש מופיע אצל כולם, וקבצי הלוג מראים כל סוג פעולה.

## חלק 6: צ'אט (TeamMember#6)

מה החלק משלים: דרישות 9.a עד 9.f (סעיף 9.g מגיע בחינם עם חסימת ההתחברות הכפולה של #2).

> **ה-API של החלק הזה. זה ה-API שלנו. עומדים בו בדיוק; כל שינוי דורש קודם הסכמה של הצוות.**
>
> מספק: `ChatMessage`, `ChatMediator` (כולל `userOnline` / `userOffline` עבור #2), פקודות `CHAT_*`, וההודעות `PUSH|CHAT_START`, `PUSH|CALLBACK`.
>
> משתמש ב: `SessionManager.getOnlineInBranch`, `getHandler` ו-`Permissions` (#2), `Logger.log` ו-`saveChat` (#5), והתשתית של חלק 1, כולל `ClientHandler.getRemoteHost`.
>
> עבודה עצמאית: `getOnlineInBranch` מזויף שמחזיר שני עובדי בדיקה.

דימוי: תחשבו על מוקד שירות. אם כל הנציגים תפוסים, הפנייה נכנסת לתור, וכשנציג מתפנה הוא מקבל הודעה כמו "דנה מסניף 1 ניסתה להשיג אותך".

הרצאות ללמוד: 08, 09, 10, 05.

**הוחלט ב-3.12.2026: טקסט הצ'אט עובר ישירות בין שתי העמדות.** לפי המסמך, בסוף החיבור אין קשר לשרת, אבל הוא יודע שהמשתמשים X ו-Y עסוקים. תחשבו על מרכזנית: היא מחברת את השיחה ורואה ששני הקווים תפוסים, אבל לא מקשיבה. לכן השרת מתאים בין אנשים, מחזיק את תור ההמתנה ויודע מי עסוק. אחרי ההתאמה, שתי העמדות מדברות דרך socket משלהן. כל עמדה פותחת `ServerSocket` קטן לצ'אט אחרי ההתחברות (הרצאה 10) ומדווחת את הפורט עם `CHAT_READY`; המבקש מקבל את ה-host וה-port של הצד השני ומתחבר אליו.

תבניות עיצוב: Mediator (בשרת, `ChatMediator` הוא היחיד שמחליט מי מדבר עם מי: מתאים בין עובדים ומוסר להם את הכתובת. בעמדה המארחת, `ChatRoom` הוא מתווך קטן שמעביר כל הודעה לכל מי שמחובר אליו, וכך מנהל שמצטרף רואה את שני הצדדים), Observer (מי שמחכה בתור מקבל התראה כשמישהו מתפנה), ו-State (כל עובד נמצא במצב FREE או IN\_CHAT, והמצב קובע מה מותר לו).

סדר העבודה:

1. בשרת: המצבים FREE ו-IN\_CHAT לכל עובד מחובר, ועוד ה-host וה-port של הצ'אט שלו (מ-`CHAT_READY` ומ-`getRemoteHost`).
2. בעמדה: `ServerSocket` לצ'אט ב-thread משלו שמקבל חיבורים ישירים (הרצאה 10), thread קורא לכל חיבור, ו-`ChatRoom` בצד המארח שמעביר כל שורה לאחרים. כדאי לבדוק קודם עם שתי עמדות ו-host ו-port קבועים, בלי השרת.
3. פתיחת שיחה אם מישהו פנוי: השרת מסמן את שניהם IN\_CHAT, שולח `CHAT_START` לנבחר, ומחזיר למבקש את ה-host וה-port. המבקש מתחבר ישירות.
4. אחרת, ChatRequest נכנס לתור (LinkedList, FIFO).
5. כשמישהו מתפנה (שולח `CHAT_LEAVE`, מתנתק או מתחבר), שולחים לו הודעה על מי שחיכה.
6. הצטרפות של מנהל משמרת: מקבל מהשרת את הכתובת של העמדה המארחת ומתחבר אליה.
7. מצב צ'אט בלקוח, עם /exit ליציאה.
8. רישום השיחה ללוג (מי, מתי, כמה זמן) בלי לראות את הטקסט. כדי לשמור את הטקסט המלא, העמדה שולחת אותו פעם אחת עם `CHAT_SAVE`.

דוגמה:

```java
private final HashMap<Integer, LinkedList<ChatRequest>> waiting = new HashMap<>();
public synchronized void requestChat(Employee from, int targetBranch) {
    for (Employee e : SessionManager.getInstance().getOnlineInBranch(targetBranch)) {
        if (states.get(e) == State.FREE) {
            startSession(from, e);
            return;
        }
    }
    if (!waiting.containsKey(targetBranch)) {
        waiting.put(targetBranch, new LinkedList<>());
    }
    waiting.get(targetBranch).addLast(new ChatRequest(from, LocalDateTime.now()));
    send(from, "PUSH|INFO|No one is free. You'll be notified.");
}
public synchronized void becameFree(Employee e) {
    states.put(e, State.FREE);
    LinkedList<ChatRequest> queue = waiting.get(e.getBranchId());
    if (queue != null && !queue.isEmpty()) {
        ChatRequest next = queue.removeFirst();
        send(e, "PUSH|CALLBACK|" + next.getFrom().getName() + " tried to reach you");
    }
}
```

לשים לב: התנתקות באמצע שיחה; קיפאון (deadlock, בעיית הפילוסופים הסועדים). להשתמש במנעול אחד בלבד, על המתווך.

מתי זה גמור: שיחה בין שני סניפים עובדת, התור וההודעה החוזרת עובדים, מנהל יכול להצטרף, והשיחה נרשמת בלוג.

## לוח זמנים

הנחה: כשישה שבועות, כי המסמך לא נותן תאריך הגשה.

1. שבוע 1, חוזים: TeamMember#1 מקים את מאגר ה-Git; כל אחד מעלה את ה-stubs שלו; שולחים למרצה את השאלות.
2. שבוע 2, שלד: השרת והלקוח של TeamMember#1 עובדים מקצה לקצה עם ההתחברות של TeamMember#2; שאר החברים בונים לוגיקה עם בדיקות.
3. שבועות 3 עד 4, פיצ'רים: ממזגים פעמיים בשבוע.
4. שבוע 5: חיבור הכל יחד וחיזוק.
5. שבוע 6: ליטוש וחזרה על ההדגמה.

## שאלות למרצה

- [x] האם מצופה ממשק קונסולה? (כולם)

  נענה ב-3.12.2026: כן, כל הפרויקט הוא אפליקציית קונסול.
- [x] שמירת נתונים: בהרצאה 04 אין מסד נתונים, אז האם קבצי טקסט מספיקים? האם הנתונים צריכים לשרוד הפעלה מחדש של השרת? (#1)

  נענה ב-3.12.2026: הנתונים נשמרים בקבצים. שרידה אחרי הפעלה מחדש לא חובה, אבל אצלנו זה זול (כל שירות טוען את הקובץ שלו בהפעלה), אז עושים את זה.
- [x] מה הכוונה במשפט על הצ'אט שיודע שמשתמשים X ו-Y עסוקים? האם הכוונה לשיחה ישירה בין שני מחשבים? (#6)

  נענה ב-3.12.2026: כן. הצ'אט בין X ל-Y לא עובר דרך השרת, אבל השרת יודע שהם מחוברים. חלק 6 וה-API של הצוות עודכנו בהתאם.
- [ ] אנחנו מתכננים Mediator, Observer ו-State מהרצאה 08 עבור הצ'אט. האם זה מה שאתה מצפה לו? (#6)
- [ ] לאן מנותבת פנייה לסניף, ומה בדיוק נחשב "פנוי"? (#6)
- [ ] האם מנהל משמרת יכול להצטרף לכל שיחה בסניף שלו, ומה הוא רואה? (#6)
- [ ] מה המבצעים לכל סוג לקוח, והאם יש שדרוג אוטומטי? (#5)
- [ ] האם קנייה פירושה חידוש מלאי? האם כל מכירה דורשת לקוח רשום? (#4)
- [ ] מה הכוונה ב"מעט פרטיות לעובדים"? (#3)
- [ ] האם קובץ txt ופתיחה ב-notepad.exe מספיקים? דוחות יומיים בלבד או גם טווח תאריכים? (#3)
- [ ] חוקי סיסמה; האם מנהל המערכת הוא גם עובד; בהתחברות כפולה לחסום את החדשה או לנתק את הישנה? (#2)
- [ ] אילו הרשאות יש לכל תפקיד? (#2)
- [ ] בדיקות: JUnit? לאילו חלקים? (כולם)
- [ ] איזו גרסת Java? מותר להשתמש במשהו שלא נלמד בהרצאות (למשל פתיחת Notepad מהקוד)? (כולם)
- [ ] תאריך הגשה, צורת ההגשה, והאם יש בחינה אישית? (כולם)
