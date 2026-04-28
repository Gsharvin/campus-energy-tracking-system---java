package services;

import db.DatabaseManager;
import fileio.ReportGenerator;
import models.*;
import utils.AppConstants;
import utils.EnergyCalculator;

import java.util.ArrayList;
import java.util.List;

/**
 * Core business-logic layer. Bridges the GUI with DatabaseManager (MySQL)
 * and ReportGenerator (file fallback). Provides unified APIs for all operations.
 */
public class EnergyService {

    private final DatabaseManager db;
    private final ReportGenerator fileIO;

    // In-memory cache for file-based mode (when DB unavailable)
    private final List<String[]>  cachedDevices = new ArrayList<>();
    private final List<String[]>  cachedRecords = new ArrayList<>();
    private int nextDeviceId = 1;
    private int nextRecordId = 1;

    public EnergyService() {
        this.db     = DatabaseManager.getInstance();
        this.fileIO = new ReportGenerator();

        if (!db.isConnected()) {
            // Load existing CSV data into memory
            cachedDevices.addAll(fileIO.loadDevicesCSV());
            cachedRecords.addAll(fileIO.loadRecordsCSV());
            nextDeviceId = cachedDevices.size() + 1;
            nextRecordId = cachedRecords.size() + 1;
            System.out.println("[Service] Running in FILE mode. Devices loaded: " + cachedDevices.size());
        }
    }

    // ==================== DEVICE OPERATIONS ====================

    public int addDevice(String name, String type, String location,
                          double wattRating, String extraInfo, String installedDate) {
        if (db.isConnected()) {
            return db.insertDevice(name, type, location, wattRating, extraInfo, installedDate);
        } else {
            int id = nextDeviceId++;
            String[] row = { String.valueOf(id), name, type, location,
                             String.valueOf(wattRating), extraInfo, "1", installedDate, type };
            cachedDevices.add(row);
            fileIO.saveDeviceCSV(row);
            return id;
        }
    }

    public List<String[]> getAllDevices() {
        return db.isConnected() ? db.getAllDevices() : new ArrayList<>(cachedDevices);
    }

    public boolean updateDevice(int id, String name, String location,
                                double wattRating, String extraInfo) {
        if (db.isConnected()) {
            return db.updateDevice(id, name, location, wattRating, extraInfo);
        } else {
            for (String[] d : cachedDevices) {
                if (d[0].equals(String.valueOf(id))) {
                    d[1] = name; d[3] = location;
                    d[4] = String.valueOf(wattRating); d[5] = extraInfo;
                    return true;
                }
            }
            return false;
        }
    }

    public boolean deleteDevice(int id) {
        if (db.isConnected()) {
            return db.deleteDevice(id);
        } else {
            return cachedDevices.removeIf(d -> d[0].equals(String.valueOf(id)));
        }
    }

    // ==================== ENERGY LOGGING ====================

    /**
     * Logs an energy record for the given device.
     * Calculates energy consumption via the device model, then persists.
     */
    public boolean logEnergy(int deviceId, String deviceName, String deviceType,
                             double wattRating, double hoursUsed, String notes) {
        double kwh  = EnergyCalculator.calculateKWh(wattRating, hoursUsed);
        double cost = EnergyCalculator.calculateCost(kwh);

        EnergyRecord record = new EnergyRecord(deviceId, deviceName, deviceType, hoursUsed, kwh);
        record.setNotes(notes);

        if (db.isConnected()) {
            return db.insertRecord(deviceId, deviceName, deviceType, hoursUsed, kwh, cost, notes);
        } else {
            int id = nextRecordId++;
            record.setId(id);
            cachedRecords.add(0, record.toCSV().split(",", -1));
            fileIO.saveRecordCSV(record);
            return true;
        }
    }

    // ==================== FETCH RECORDS ====================

    public List<String[]> getAllRecords() {
        return db.isConnected() ? db.getAllRecords() : new ArrayList<>(cachedRecords);
    }

    public List<String[]> getTodayRecords() {
        return db.isConnected() ? db.getTodayRecords() : new ArrayList<>(cachedRecords);
    }

    // ==================== DASHBOARD STATS ====================

    public int   getTotalDeviceCount()    { return db.isConnected() ? db.getTotalDeviceCount()    : cachedDevices.size(); }
    public double getTotalEnergyToday()   { return db.isConnected() ? db.getTotalEnergyToday()   : sumKwh(cachedRecords); }
    public double getTotalEnergyAllTime() { return db.isConnected() ? db.getTotalEnergyAllTime() : sumKwh(cachedRecords); }
    public int   getHighAlertCountToday(){ return db.isConnected() ? db.getHighAlertCountToday() : countHighAlerts(cachedRecords); }

    // ==================== ANALYTICS ====================

    public List<String[]> getTopConsumers(int limit) {
        return db.isConnected() ? db.getTopConsumers(limit) : fileTopConsumers(limit);
    }

    public List<String[]> getConsumptionByType() {
        return db.isConnected() ? db.getConsumptionByType() : new ArrayList<>();
    }

    public List<String[]> getLast7DaysTrend() {
        return db.isConnected() ? db.getLast7DaysTrend() : new ArrayList<>();
    }

    // ==================== REPORTS ====================

    public String generateSummaryReport() {
        List<String[]> devices = getAllDevices();
        List<String[]> records = getAllRecords();
        double kwh  = getTotalEnergyAllTime();
        double cost = EnergyCalculator.calculateCost(kwh);
        return fileIO.generateSummaryReport(devices, records, kwh, cost);
    }

    public String generateAlertReport() {
        return fileIO.generateAlertReport(getAllRecords());
    }

    public boolean isDBConnected() { return db.isConnected(); }

    // ==================== SEED DEMO DATA ====================

    public void seedDemoDataIfEmpty() {
        if (getTotalDeviceCount() > 0) return;
        System.out.println("[Service] Seeding demo data...");

        Object[][] demos = {
            {"Computer Lab PC Array", "ELECTRICAL", "Block A - Lab 101", 3200.0, "Desktop Computer"},
            {"Central AC Unit 1",     "HVAC",       "Block A - Ground Floor", 4500.0, "2 Ton HVAC"},
            {"Library LED Panels",    "LIGHTING",   "Library - All Floors",   50.0, "LED x40"},
            {"Projector Room B202",   "ELECTRICAL", "Block B - Seminar Hall",  350.0, "Projector"},
            {"Staff Room AC",         "HVAC",       "Admin Block - 2nd Floor", 2800.0, "1.5 Ton HVAC"},
            {"Corridor Tube Lights",  "LIGHTING",   "Main Corridor",           36.0, "CFL x30"},
            {"Server Room",           "ELECTRICAL", "Block C - Basement",      6000.0, "Server Rack"},
            {"Canteen AC",            "HVAC",       "Canteen Block",           3500.0, "2 Ton HVAC"},
        };

        for (Object[] d : demos) {
            addDevice((String)d[0], (String)d[1], (String)d[2],
                      (Double)d[3], (String)d[4], "2024-01-15");
        }

        // Seed some energy records
        List<String[]> devices = getAllDevices();
        double[][] hours = {{8,6,10,4,7,12,24,5},{6,5,8,3,6,10,20,4},{7,8,9,5,5,11,22,6}};
        for (double[] dayH : hours) {
            for (int i = 0; i < devices.size() && i < dayH.length; i++) {
                String[] d = devices.get(i);
                int id = Integer.parseInt(d[0]);
                double watts = Double.parseDouble(d[4]);
                logEnergy(id, d[1], d[2], watts, dayH[i], "");
            }
        }
        System.out.println("[Service] Demo data seeded.");
    }

    // ==================== HELPERS ====================

    private double sumKwh(List<String[]> records) {
        double sum = 0;
        for (String[] r : records) {
            try { sum += Double.parseDouble(r[5]); } catch (Exception ignored) {}
        }
        return sum;
    }

    private int countHighAlerts(List<String[]> records) {
        int count = 0;
        for (String[] r : records) {
            try {
                if (Double.parseDouble(r[5]) >= AppConstants.HIGH_THRESHOLD_KWH) count++;
            } catch (Exception ignored) {}
        }
        return count;
    }

    private List<String[]> fileTopConsumers(int limit) {
        List<String[]> list = new ArrayList<>(cachedRecords);
        list.sort((a, b) -> {
            try { return Double.compare(Double.parseDouble(b[5]), Double.parseDouble(a[5])); }
            catch (Exception e) { return 0; }
        });
        return list.size() > limit ? list.subList(0, limit) : list;
    }

    public void shutdown() { db.close(); }
}
