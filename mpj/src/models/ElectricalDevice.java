package models;

import utils.EnergyCalculator;

/** General electrical devices: computers, projectors, servers. */
public class ElectricalDevice extends Device {

    private String subtype;

    public ElectricalDevice(int id, String name, String location,
                            double wattRating, String subtype) {
        super(id, name, location, wattRating);
        this.subtype = subtype;
    }

    public ElectricalDevice(int id, String name, String location,
                            double wattRating, String subtype, String installedDate) {
        super(id, name, location, wattRating, installedDate);
        this.subtype = subtype;
    }

    @Override
    public double getEnergyConsumption(double hoursUsed) {
        return EnergyCalculator.calculateKWh(wattRating, hoursUsed);
    }

    @Override public String getCategory()    { return "ELECTRICAL"; }
    @Override public String getDescription() { return subtype + " - Standard electrical device"; }

    public String getSubtype()         { return subtype; }
    public void   setSubtype(String s) { this.subtype = s; }
}
