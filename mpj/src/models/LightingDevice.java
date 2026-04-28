package models;

import utils.AppConstants;
import utils.EnergyCalculator;

/** Lighting installations: LED arrays, tube lights, street lights. */
public class LightingDevice extends Device {

    private String lightType; // LED, CFL, Fluorescent, Incandescent
    private int    bulbCount;

    public LightingDevice(int id, String name, String location,
                          double wattRating, String lightType, int bulbCount) {
        super(id, name, location, wattRating);
        this.lightType = lightType;
        this.bulbCount = bulbCount;
    }

    public LightingDevice(int id, String name, String location,
                          double wattRating, String lightType, int bulbCount, String installedDate) {
        super(id, name, location, wattRating, installedDate);
        this.lightType = lightType;
        this.bulbCount = bulbCount;
    }

    @Override
    public double getEnergyConsumption(double hoursUsed) {
        double factor = lightType.equalsIgnoreCase("LED")
                        ? AppConstants.LIGHTING_EFFICIENCY_FACTOR : 1.0;
        double totalWatts = wattRating * bulbCount * factor;
        return EnergyCalculator.calculateKWh(totalWatts, hoursUsed);
    }

    @Override public String getCategory()    { return "LIGHTING"; }
    @Override public String getDescription() { return lightType + " x" + bulbCount + " units"; }

    public String getLightType()        { return lightType; }
    public int    getBulbCount()        { return bulbCount; }
    public void   setLightType(String t){ this.lightType = t; }
    public void   setBulbCount(int c)   { this.bulbCount = c; }
}
