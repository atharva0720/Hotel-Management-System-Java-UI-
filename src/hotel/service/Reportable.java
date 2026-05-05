package hotel.service;

/**
 * Reportable interface – second interface demonstrating multiple interface use.
 * Services that can generate reports implement this.
 */
public interface Reportable {
    /**
     * Generate a plain-text report and also write it to a file.
     * Demonstrates File I/O requirement.
     */
    String generateReport() throws Exception;
}
