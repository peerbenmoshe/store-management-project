package store.part_3_employees;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;

/**
 * Saves a report to a .txt file and opens it in Notepad (requirement 7).
 * Runs on the client, so the report opens on the employee's own computer.
 * <p>
 * Saving with PrintWriter is lecture 04. Opening Notepad with ProcessBuilder is
 * NOT from the lectures and works on Windows only; on other systems the file is
 * still saved and its path is printed.
 */
public class ReportViewer {
    /** Reports are saved in this folder, next to the client program. */
    public static final String FOLDER = "reports";

    private ReportViewer() { }

    /**
     * Saves the text to reports/&lt;name&gt;-&lt;time&gt;.txt and opens it in Notepad.
     *
     * @param name a short file name without spaces, for example "sales-by-branch"
     * @param text the report text
     * @return the saved file, or null if it could not be saved
     */
    public static File saveAndOpen(String name, String text) {
        File file = save(name, text);
        if (file == null) return null;
        try {
            // NOT FROM LECTURES: starts Windows Notepad with the file (Windows only).
            new ProcessBuilder("notepad.exe", file.getAbsolutePath()).start();
            System.out.println("Opened in Notepad: " + file.getPath());
        } catch (IOException e) {
            System.out.println("Could not open Notepad (it exists only on Windows). The report is saved in "
                    + file.getAbsolutePath());
        }
        return file;
    }

    /**
     * Saves the text with PrintWriter (lecture 04).
     *
     * @return the saved file, or null on error
     */
    public static File save(String name, String text) {
        File folder = new File(FOLDER);
        folder.mkdirs();
        // ':' is not allowed in Windows file names, so the time uses '-' instead.
        String time = LocalDateTime.now().withNano(0).toString().replace(':', '-');
        File file = new File(folder, name + "-" + time + ".txt");
        PrintWriter pw = null;
        try {
            pw = new PrintWriter(file);
            // Notepad on old Windows needs "\r\n" to show line breaks.
            pw.print(text.replace("\r\n", "\n").replace("\n", "\r\n"));
            return file;
        } catch (IOException e) {
            System.out.println("Could not save the report: " + e.getMessage());
            return null;
        } finally {
            if (pw != null) pw.close();       // the data is written only after close
        }
    }
}
