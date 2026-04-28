package models;

import utils.EnergyCalculator;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Represents a single energy usage log entry for a device. */
public class EnergyRecord {

    private int    id;
    private int    deviceId;
    private String deviceName;
    private String deviceType;
    private double hoursUsed;
    private double energyKWh;
    private double costINR;
    private String recordedAt;
    private String notes;

    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public EnergyRecord(int id, int deviceId, String deviceName, String deviceType,
                        double hoursUsed, double energyKWh, String recordedAt, String notes) {
        this.id         = id;
        this.deviceId   = deviceId;
        this.deviceName = deviceName;
        this.deviceType = deviceType;
        this.hoursUsed  = hoursUsed;
        this.energyKWh  = energyKWh;
        this.costINR    = EnergyCalculator.calculateCost(energyKWh);
        this.recordedAt = recordedAt;
        this.notes      = notes == null ? "" : notes;
    }

    /** Convenience constructor — auto timestamp, id=0. */
    public EnergyRecord(int deviceId, String deviceName, String deviceType,
                        double hoursUsed, double energyKWh) {
        this(0, deviceId, deviceName, deviceType, hoursUsed, energyKWh,
             LocalDateTime.now().format(FMT), "");
    }

    public boolean isHighConsumption() { return EnergyCalculator.isHighConsumption(energyKWh); }
    public String  getLevel()          { return EnergyCalculator.getLevel(energyKWh); }

    public String toCSV() {
        return String.join(",",
            String.valueOf(id), String.valueOf(deviceId), deviceName, deviceType,
            String.valueOf(hoursUsed), String.format("%.4f", energyKWh),
            String.format("%.2f", costINR), recordedAt, notes);
    }

    // Getters
    public int    getId()         { return id; }
    public void   setId(int id)   { this.id = id; }
    public int    getDeviceId()   { return deviceId; }
    public String getDeviceName() { return deviceName; }
    public String getDeviceType() { return deviceType; }
    public double getHoursUsed()  { return hoursUsed; }
    public double getEnergyKWh()  { return energyKWh; }
    public double getCostINR()    { return costINR; }
    public String getRecordedAt() { return recordedAt; }
    public String getNotes()      { return notes; }
    public void   setNotes(String n){ this.notes = n; }

    @Override
    public String toString() {
        return String.format("Record[%d] %s | %.1fh | %.3f kWh | INR %.2f | %s",
            id, deviceName, hoursUsed, energyKWh, costINR, recordedAt);
    }
}
