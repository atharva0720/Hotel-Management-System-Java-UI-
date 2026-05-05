package hotel.util;

import hotel.service.ReportService;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * BackupThread – demonstrates Multithreading.
 * Runs as a daemon thread in the background, periodically auto-saving a report.
 */
public class BackupThread extends Thread {

    private volatile boolean running = true;
    private final long intervalMs;
    private final StatusCallback callback;

    public interface StatusCallback {
        void onStatus(String message);
    }

    public BackupThread(long intervalMinutes, StatusCallback callback) {
        this.intervalMs = intervalMinutes * 60 * 1000;
        this.callback   = callback;
        setDaemon(true);        // Daemon thread – stops when JVM exits
        setName("BackupThread");
    }

    @Override
    public void run() {
        callback.onStatus("🔄 Backup thread started (interval: " + (intervalMs / 60000) + " min)");
        while (running) {
            try {
                Thread.sleep(intervalMs);
                if (!running) break;

                ReportService rs = new ReportService();
                rs.generateReport();   // also writes to file (File I/O)

                String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
                callback.onStatus("✅ Auto-backup completed at " + time);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                callback.onStatus("⚠ Backup failed: " + e.getMessage());
            }
        }
    }

    /** Gracefully stop the thread. */
    public void stopBackup() {
        running = false;
        interrupt();
    }
}
