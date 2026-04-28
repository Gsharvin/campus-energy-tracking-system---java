package db;

import utils.AppConstants;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Singleton DatabaseManager: JDBC connectivity + CRUD for devices & energy_records.
 * Gracefully falls back to file-mode if MySQL is unavailable.
 */
public class DatabaseManager {

    private static DatabaseManager instance;
    private Connection connection;
    private boolean connected = false;

    private DatabaseManager() { connect(); }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) instance = new DatabaseManager();
        return instance;
    }

    // ==================== CONNECTION ====================

    private void connect() {
        try {
            Class.forName(AppConstants.DB_DRIVER);
            connection = DriverManager.getConnection(
                AppConstants.DB_URL, AppConstants.DB_USER, AppConstants.DB_PASSWORD);
            connected = true;
            System.out.println("[DB] MySQL connected.");
            initSchema();
        } catch (ClassNotFoundException e) {
            System.err.println("[DB] JDBC driver not found. Falling back to file mode.");
        } catch (SQLException e) {
            System.err.println("[DB] Connection failed: " + e.getMessage() + ". Falling back to file mode.");
        }
    }

    private void initSchema() throws SQLException {
        String devices = "CREATE TABLE IF NOT EXISTS devices (" +
            "id INT AUTO_INCREMENT PRIMARY KEY," +
            "name VARCHAR(100) NOT NULL," +
            "type ENUM('ELECTRICAL','HVAC','LIGHTING') NOT NULL," +
            "location VARCHAR(120)," +
            "watt_rating DOUBLE NOT NULL," +
            "extra_info VARCHAR(200)," +
            "active TINYINT(1) DEFAULT 1," +
            "installed_date VARCHAR(20)," +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";

        String records = "CREATE TABLE IF NOT EXISTS energy_records (" +
            "id INT AUTO_INCREMENT PRIMARY KEY," +
            "device_id INT NOT NULL," +
            "device_name VARCHAR(100)," +
            "device_type VARCHAR(20)," +
            "hours_used DOUBLE NOT NULL," +
            "energy_kwh DOUBLE NOT NULL," +
            "cost_inr DOUBLE NOT NULL," +
            "notes TEXT," +
            "recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
            "FOREIGN KEY (device_id) REFERENCES devices(id) ON DELETE CASCADE)";

        try (Statement s = connection.createStatement()) {
            s.execute(devices);
            s.execute(records);
        }
        System.out.println("[DB] Schema ready.");
    }

    public boolean isConnected() { return connected; }

    // ==================== DEVICE CRUD ====================

    public int insertDevice(String name, String type, String location,
                            double wattRating, String extraInfo, String installedDate) {
        if (!connected) return -1;
        String sql = "INSERT INTO devices (name,type,location,watt_rating,extra_info,installed_date) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name); ps.setString(2, type); ps.setString(3, location);
            ps.setDouble(4, wattRating); ps.setString(5, extraInfo); ps.setString(6, installedDate);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getInt(1) : -1;
        } catch (SQLException e) { System.err.println("[DB] insertDevice: " + e.getMessage()); }
        return -1;
    }

    /** Returns rows: [id, name, type, location, watt_rating, extra_info, active, installed_date] */
    public List<String[]> getAllDevices() {
        List<String[]> list = new ArrayList<>();
        if (!connected) return list;
        String sql = "SELECT id,name,type,location,watt_rating,extra_info,active,installed_date FROM devices ORDER BY id";
        try (Statement s = connection.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            while (rs.next())
                list.add(new String[]{ rs.getString(1), rs.getString(2), rs.getString(3),
                    rs.getString(4), rs.getString(5), rs.getString(6),
                    rs.getString(7), rs.getString(8) });
        } catch (SQLException e) { System.err.println("[DB] getAllDevices: " + e.getMessage()); }
        return list;
    }

    public boolean updateDevice(int id, String name, String location,
                                double wattRating, String extraInfo) {
        if (!connected) return false;
        String sql = "UPDATE devices SET name=?,location=?,watt_rating=?,extra_info=? WHERE id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name); ps.setString(2, location);
            ps.setDouble(3, wattRating); ps.setString(4, extraInfo); ps.setInt(5, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[DB] updateDevice: " + e.getMessage()); }
        return false;
    }

    public boolean deleteDevice(int id) {
        if (!connected) return false;
        String sql = "DELETE FROM devices WHERE id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[DB] deleteDevice: " + e.getMessage()); }
        return false;
    }

    // ==================== ENERGY RECORDS CRUD ====================

    public boolean insertRecord(int deviceId, String deviceName, String deviceType,
                                double hoursUsed, double energyKWh, double costINR, String notes) {
        if (!connected) return false;
        String sql = "INSERT INTO energy_records (device_id,device_name,device_type,hours_used,energy_kwh,cost_inr,notes) VALUES(?,?,?,?,?,?,?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, deviceId); ps.setString(2, deviceName); ps.setString(3, deviceType);
            ps.setDouble(4, hoursUsed); ps.setDouble(5, energyKWh);
            ps.setDouble(6, costINR); ps.setString(7, notes);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[DB] insertRecord: " + e.getMessage()); }
        return false;
    }

    /** Returns: [id, device_id, device_name, device_type, hours_used, energy_kwh, cost_inr, notes, recorded_at] */
    public List<String[]> getAllRecords() {
        List<String[]> list = new ArrayList<>();
        if (!connected) return list;
        String sql = "SELECT id,device_id,device_name,device_type,hours_used,energy_kwh,cost_inr,notes,recorded_at FROM energy_records ORDER BY recorded_at DESC";
        try (Statement s = connection.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            while (rs.next())
                list.add(new String[]{ rs.getString(1), rs.getString(2), rs.getString(3),
                    rs.getString(4), rs.getString(5), rs.getString(6),
                    rs.getString(7), rs.getString(8), rs.getString(9) });
        } catch (SQLException e) { System.err.println("[DB] getAllRecords: " + e.getMessage()); }
        return list;
    }

    public List<String[]> getTodayRecords() {
        List<String[]> list = new ArrayList<>();
        if (!connected) return list;
        String sql = "SELECT id,device_id,device_name,device_type,hours_used,energy_kwh,cost_inr,notes,recorded_at FROM energy_records WHERE DATE(recorded_at)=CURDATE() ORDER BY recorded_at DESC";
        try (Statement s = connection.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            while (rs.next())
                list.add(new String[]{ rs.getString(1), rs.getString(2), rs.getString(3),
                    rs.getString(4), rs.getString(5), rs.getString(6),
                    rs.getString(7), rs.getString(8), rs.getString(9) });
        } catch (SQLException e) { System.err.println("[DB] getTodayRecords: " + e.getMessage()); }
        return list;
    }

    // ==================== ANALYTICS QUERIES ====================

    public int getTotalDeviceCount() {
        if (!connected) return 0;
        try (Statement s = connection.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM devices")) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) { return 0; }
    }

    public double getTotalEnergyToday() {
        if (!connected) return 0;
        try (Statement s = connection.createStatement();
             ResultSet rs = s.executeQuery("SELECT IFNULL(SUM(energy_kwh),0) FROM energy_records WHERE DATE(recorded_at)=CURDATE()")) {
            return rs.next() ? rs.getDouble(1) : 0;
        } catch (SQLException e) { return 0; }
    }

    public double getTotalEnergyAllTime() {
        if (!connected) return 0;
        try (Statement s = connection.createStatement();
             ResultSet rs = s.executeQuery("SELECT IFNULL(SUM(energy_kwh),0) FROM energy_records")) {
            return rs.next() ? rs.getDouble(1) : 0;
        } catch (SQLException e) { return 0; }
    }

    public int getHighAlertCountToday() {
        if (!connected) return 0;
        try (Statement s = connection.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM energy_records WHERE DATE(recorded_at)=CURDATE() AND energy_kwh>=" + AppConstants.HIGH_THRESHOLD_KWH)) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) { return 0; }
    }

    /** Returns: [device_name, device_type, total_kwh] top N consumers. */
    public List<String[]> getTopConsumers(int limit) {
        List<String[]> list = new ArrayList<>();
        if (!connected) return list;
        String sql = "SELECT device_name, device_type, SUM(energy_kwh) as total FROM energy_records GROUP BY device_id,device_name,device_type ORDER BY total DESC LIMIT " + limit;
        try (Statement s = connection.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            while (rs.next())
                list.add(new String[]{ rs.getString(1), rs.getString(2), String.format("%.2f", rs.getDouble(3)) });
        } catch (SQLException e) { System.err.println("[DB] topConsumers: " + e.getMessage()); }
        return list;
    }

    /** Returns: [device_type, total_kwh] grouped by type. */
    public List<String[]> getConsumptionByType() {
        List<String[]> list = new ArrayList<>();
        if (!connected) return list;
        String sql = "SELECT device_type, SUM(energy_kwh) as total FROM energy_records GROUP BY device_type ORDER BY total DESC";
        try (Statement s = connection.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            while (rs.next())
                list.add(new String[]{ rs.getString(1), String.format("%.2f", rs.getDouble(2)) });
        } catch (SQLException e) { System.err.println("[DB] consumptionByType: " + e.getMessage()); }
        return list;
    }

    /** Returns last 7 days daily totals: [date_str, total_kwh] */
    public List<String[]> getLast7DaysTrend() {
        List<String[]> list = new ArrayList<>();
        if (!connected) return list;
        String sql = "SELECT DATE(recorded_at) as day, SUM(energy_kwh) as total FROM energy_records WHERE recorded_at >= CURDATE()-INTERVAL 6 DAY GROUP BY day ORDER BY day";
        try (Statement s = connection.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            while (rs.next())
                list.add(new String[]{ rs.getString(1), String.format("%.2f", rs.getDouble(2)) });
        } catch (SQLException e) { System.err.println("[DB] trend: " + e.getMessage()); }
        return list;
    }

    public void close() {
        try { if (connection != null && !connection.isClosed()) connection.close(); }
        catch (SQLException e) { System.err.println("[DB] close: " + e.getMessage()); }
    }
}
