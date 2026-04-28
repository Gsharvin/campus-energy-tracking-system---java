package fileio;

import models.EnergyRecord;
import utils.AppConstants;
import utils.EnergyCalculator;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles text/CSV file I/O for report generation and fallback data storage.
 * Demonstrates: BufferedWriter, BufferedReader, FileWriter, FileReader.
 */
public class ReportGenerator {

    private static final DateTimeFormatter FNAME_FMT   = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final DateTimeFormatter DISPLAY_FMT = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss");

    public ReportGenerator() {
        try {
            Files.createDirectories(Paths.get(AppConstants.REPORTS_DIR));
            Files.createDirectories(Paths.get(AppConstants.DATA_DIR));
        } catch (IOException e) {
            System.err.println("[Report] Cannot create directories: " + e.getMessage());
        }
    }

    // ==================== SAVE DEVICE TO CSV (fallback) ====================

    public void saveDeviceCSV(String[] deviceRow) {
        File f = new File(AppConstants.DEVICES_FILE);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(f, true))) {
            bw.write(String.join(",", deviceRow));
            bw.newLine();
        } catch (IOException e) {
            System.err.println("[Report] saveDeviceCSV: " + e.getMessage());
        }
    }

    public List<String[]> loadDevicesCSV() {
        List<String[]> list = new ArrayList<>();
        File f = new File(AppConstants.DEVICES_FILE);
        if (!f.exists()) return list;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) list.add(line.split(",", -1));
            }
        } catch (IOException e) {
            System.err.println("[Report] loadDevicesCSV: " + e.getMessage());
        }
        return list;
    }

    public void saveRecordCSV(EnergyRecord r) {
        File f = new File(AppConstants.RECORDS_FILE);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(f, true))) {
            bw.write(r.toCSV());
            bw.newLine();
        } catch (IOException e) {
            System.err.println("[Report] saveRecordCSV: " + e.getMessage());
        }
    }

    public List<String[]> loadRecordsCSV() {
        List<String[]> list = new ArrayList<>();
        File f = new File(AppConstants.RECORDS_FILE);
        if (!f.exists()) return list;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) list.add(line.split(",", -1));
            }
        } catch (IOException e) {
            System.err.println("[Report] loadRecordsCSV: " + e.getMessage());
        }
        return list;
    }

    // ==================== REPORT GENERATION ====================

    public String generateSummaryReport(List<String[]> devices, List<String[]> records,
                                        double totalKWh, double totalCost) {
        String ts   = LocalDateTime.now().format(DISPLAY_FMT);
        String file = AppConstants.REPORTS_DIR + File.separator
                    + "report_summary_" + LocalDateTime.now().format(FNAME_FMT) + ".txt";

        StringBuilder sb = new StringBuilder();
        header(sb, "ENERGY CONSUMPTION SUMMARY REPORT", ts);

        sb.append("  OVERVIEW\n");
        sb.append("  " + line(50) + "\n");
        sb.append(row("Total Devices",       String.valueOf(devices.size())));
        sb.append(row("Total Records",       String.valueOf(records.size())));
        sb.append(row("Total Energy",        EnergyCalculator.formatKWh(totalKWh)));
        sb.append(row("Total Cost",          EnergyCalculator.formatCost(totalCost)));
        sb.append(row("CO2 Emissions",       String.format("%.2f kg", EnergyCalculator.estimateCO2(totalKWh))));
        sb.append("\n");

        sb.append("  REGISTERED DEVICES\n");
        sb.append("  " + line(75) + "\n");
        sb.append(String.format("  %-4s %-24s %-12s %-18s %-8s%n", "ID","Name","Type","Location","Watts"));
        sb.append("  " + line(75) + "\n");
        for (String[] d : devices) {
            sb.append(String.format("  %-4s %-24s %-12s %-18s %-8s%n",
                safe(d,0), safe(d,1), safe(d,2), safe(d,3), safe(d,4)));
        }
        sb.append("\n");

        sb.append("  ENERGY RECORDS (latest 30)\n");
        sb.append("  " + line(85) + "\n");
        sb.append(String.format("  %-22s %-12s %-8s %-12s %-22s%n","Device","Type","Hours","kWh","Timestamp"));
        sb.append("  " + line(85) + "\n");
        int cnt = 0;
        for (String[] r : records) {
            if (cnt++ >= 30) break;
            sb.append(String.format("  %-22s %-12s %-8s %-12s %-22s%n",
                safe(r,2), safe(r,3), safe(r,4), safe(r,5), safe(r,8)));
        }
        footer(sb);

        String content = sb.toString();
        writeFile(file, content);
        return content;
    }

    public String generateAlertReport(List<String[]> records) {
        String ts   = LocalDateTime.now().format(DISPLAY_FMT);
        String file = AppConstants.REPORTS_DIR + File.separator
                    + "report_alerts_" + LocalDateTime.now().format(FNAME_FMT) + ".txt";

        StringBuilder sb = new StringBuilder();
        header(sb, "HIGH CONSUMPTION ALERT REPORT", ts);

        sb.append(String.format("  Threshold : %.1f kWh per session%n%n",
                  AppConstants.HIGH_THRESHOLD_KWH));
        sb.append(String.format("  %-22s %-12s %-8s %-10s %-8s %-22s%n",
                  "Device","Type","Hours","kWh","Level","Timestamp"));
        sb.append("  " + line(90) + "\n");

        int alertCount = 0;
        for (String[] r : records) {
            double kwh = 0;
            try { kwh = Double.parseDouble(safe(r, 5)); } catch (Exception ignored) {}
            if (kwh >= AppConstants.HIGH_THRESHOLD_KWH) {
                alertCount++;
                String level = EnergyCalculator.getLevel(kwh);
                sb.append(String.format("  %-22s %-12s %-8s %-10s %-8s %-22s%n",
                    safe(r,2), safe(r,3), safe(r,4), safe(r,5), level, safe(r,8)));
            }
        }
        if (alertCount == 0) sb.append("  No high-consumption alerts found.\n");
        sb.append("\n  Total Alerts: ").append(alertCount).append("\n");
        footer(sb);

        String content = sb.toString();
        writeFile(file, content);
        return content;
    }

    // ==================== HELPERS ====================

    private void header(StringBuilder sb, String title, String ts) {
        sb.append("\n");
        sb.append("  ").append(repeatStr("=", 80)).append("\n");
        sb.append("       ").append(AppConstants.APP_NAME.toUpperCase()).append("\n");
        sb.append("       ").append(title).append("\n");
        sb.append("       Generated  : ").append(ts).append("\n");
        sb.append("       Version    : ").append(AppConstants.VERSION).append("\n");
        sb.append("  ").append(repeatStr("=", 80)).append("\n\n");
    }

    private void footer(StringBuilder sb) {
        sb.append("\n  ").append(repeatStr("=", 80)).append("\n");
        sb.append("  Report generated by ").append(AppConstants.APP_NAME)
          .append(" v").append(AppConstants.VERSION).append("\n");
        sb.append("  ").append(repeatStr("=", 80)).append("\n");
    }

    private String row(String label, String value) {
        return String.format("  %-30s: %s%n", label, value);
    }

    private String line(int n) { return repeatStr("-", n); }

    private String repeatStr(String s, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(s);
        return sb.toString();
    }

    private String safe(String[] arr, int idx) {
        return (arr != null && idx < arr.length && arr[idx] != null) ? arr[idx] : "";
    }

    private void writeFile(String path, String content) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(path))) {
            bw.write(content);
            System.out.println("[Report] Saved: " + path);
        } catch (IOException e) {
            System.err.println("[Report] writeFile failed: " + e.getMessage());
        }
    }

    public String getLastReportPath() {
        File dir = new File(AppConstants.REPORTS_DIR);
        if (!dir.exists()) return null;
        File[] files = dir.listFiles((d, n) -> n.endsWith(".txt"));
        if (files == null || files.length == 0) return null;
        File latest = files[0];
        for (File f : files) if (f.lastModified() > latest.lastModified()) latest = f;
        return latest.getAbsolutePath();
    }
}
