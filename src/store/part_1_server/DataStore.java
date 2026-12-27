package store.part_1_server;

import java.io.File;
import java.util.Vector;

/**
 * מנהל את טעינת ושמירת הקבצים של כלל השירותים בשרת (Singleton).
 * כל שירות אחראי על פורמט הקובץ שלו, והמחלקה הזו מפעילה את כולם יחד בהפעלה ובכיבוי.
 */
public class DataStore {
    public static final String DATA_DIR = "data";
    private static DataStore instance;
    private final Vector<Persistable> services = new Vector<>();

    private DataStore() {
    }

    /**
     * מחזיר את המופע היחיד של DataStore במערכת.
     */
    public static synchronized DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    /**
     * רושם שירות חדש כדי שהשרת יטען וישמור אותו אוטומטית.
     */
    public synchronized void register(Persistable service) {
        if (service != null && !services.contains(service)) {
            services.add(service);
        }
    }

    /**
     * מוודא שתיקיית data קיימת וטוען את כל השירותים הרשומים.
     */
    public synchronized void loadAll() {
        ensureDataFolder();
        for (Persistable service : services) {
            service.load();
        }
    }

    /**
     * שומר את הנתונים של כל השירותים הרשומים אל הקבצים.
     */
    public synchronized void saveAll() {
        ensureDataFolder();
        for (Persistable service : services) {
            service.save();
        }
    }

    // יוצר את תיקיית data במידה והיא עדיין לא קיימת במחשב
    private void ensureDataFolder() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
}
