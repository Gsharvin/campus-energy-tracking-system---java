package utils;

public class AppConstants {
    public static final String APP_NAME    = "Campus Energy Intelligence System";
    public static final String APP_SUB     = "Smart Sustainability Analytics Platform";
    public static final String VERSION     = "1.0.0";

    // Database
    public static final String DB_URL      = "jdbc:mysql://localhost:3306/campus_energy?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    public static final String DB_USER     = "root";
    public static final String DB_PASSWORD = "";
    public static final String DB_DRIVER   = "com.mysql.cj.jdbc.Driver";

    // File paths
    public static final String REPORTS_DIR  = "reports";
    public static final String DATA_DIR     = "data";
    public static final String DEVICES_FILE = "data/devices.csv";
    public static final String RECORDS_FILE = "data/energy_records.csv";

    // Energy
    public static final double RATE_PER_KWH             = 8.50;   // INR
    public static final double HIGH_THRESHOLD_KWH        = 5.0;
    public static final double CRITICAL_THRESHOLD_KWH    = 10.0;
    public static final double HVAC_EFFICIENCY_FACTOR    = 1.3;
    public static final double LIGHTING_EFFICIENCY_FACTOR= 0.85;

    // Device types
    public static final String TYPE_ELECTRICAL = "ELECTRICAL";
    public static final String TYPE_HVAC       = "HVAC";
    public static final String TYPE_LIGHTING   = "LIGHTING";

    private AppConstants() {}
}
