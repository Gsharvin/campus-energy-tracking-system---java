package models;

import utils.EnergyCalculator;

/**
 * Abstract base class for all campus devices.
 * Demonstrates OOP: abstraction, encapsulation, polymorphism.
 */
public abstract class Device {
    protected int    id;
    protected String name;
    protected String location;
    protected double wattRating;
    protected boolean active;
    protected String installedDate;

    public Device(int id, String name, String location, double wattRating, String installedDate) {
        this.id            = id;
        this.name          = name;
        this.location      = location;
        this.wattRating    = wattRating;
        this.active        = true;
        this.installedDate = installedDate;
    }

    public Device(int id, String name, String location, double wattRating) {
        this(id, name, location, wattRating, "N/A");
    }

    /** Abstract: each device type may calculate differently. */
    public abstract double getEnergyConsumption(double hoursUsed);

    /** Abstract: returns device category string. */
    public abstract String getCategory();

    /** Abstract: human-readable description. */
    public abstract String getDescription();

    public double getEstimatedMonthlyCost(double avgDailyHours) {
        return EnergyCalculator.calculateCost(getEnergyConsumption(avgDailyHours) * 30);
    }

    // ---- Getters & Setters ----
    public int    getId()          { return id; }
    public void   setId(int id)    { this.id = id; }
    public String getName()        { return name; }
    public void   setName(String n){ this.name = n; }
    public String getLocation()    { return location; }
    public void   setLocation(String l){ this.location = l; }
    public double getWattRating()  { return wattRating; }
    public void   setWattRating(double w){ this.wattRating = w; }
    public boolean isActive()      { return active; }
    public void   setActive(boolean a){ this.active = a; }
    public String getInstalledDate(){ return installedDate; }
    public void   setInstalledDate(String d){ this.installedDate = d; }

    @Override
    public String toString() {
        return String.format("[%s] %s @ %s (%.0fW)", getCategory(), name, location, wattRating);
    }

    public String toCSV() {
        return String.join(",",
            String.valueOf(id), name, getCategory(), location,
            String.valueOf(wattRating), String.valueOf(active), installedDate,
            getDescription());
    }
}
