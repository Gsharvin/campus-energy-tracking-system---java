package models;

import utils.AppConstants;
import utils.EnergyCalculator;

/** HVAC systems: ACs, heaters, ventilation. Uses efficiency-adjusted calculation. */
public class HVACDevice extends Device {

    private int    tonnage;
    private double eer; // Energy Efficiency Ratio

    public HVACDevice(int id, String name, String location,
                      double wattRating, int tonnage, double eer) {
        super(id, name, location, wattRating);
        this.tonnage = tonnage;
        this.eer     = eer;
    }

    public HVACDevice(int id, String name, String location,
                      double wattRating, int tonnage, double eer, String installedDate) {
        super(id, name, location, wattRating, installedDate);
        this.tonnage = tonnage;
        this.eer     = eer;
    }

    @Override
    public double getEnergyConsumption(double hoursUsed) {
        // Higher EER = better efficiency; adjust effective watts accordingly
        double effectiveWatts = wattRating * (AppConstants.HVAC_EFFICIENCY_FACTOR / Math.max(eer, 0.1));
        effectiveWatts = Math.max(effectiveWatts, wattRating);
        return EnergyCalculator.calculateKWh(effectiveWatts, hoursUsed);
    }

    @Override public String getCategory()    { return "HVAC"; }
    @Override public String getDescription() { return tonnage + " Ton HVAC (EER: " + eer + ")"; }

    public int    getTonnage()      { return tonnage; }
    public double getEer()          { return eer; }
    public void   setTonnage(int t) { this.tonnage = t; }
    public void   setEer(double e)  { this.eer = e; }
}
