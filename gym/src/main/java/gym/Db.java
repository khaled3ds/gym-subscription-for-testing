package gym;

import java.sql.*;
import java.util.*;

public class Db {
    private final Connection con;

    public Db(String url) {
        try {
            con = DriverManager.getConnection(url);
        } catch (SQLException e) { throw new IllegalStateException(e); }
        run("CREATE TABLE IF NOT EXISTS members(id INTEGER PRIMARY KEY, name TEXT, email TEXT UNIQUE, age INT, pass TEXT, role TEXT, fails INT DEFAULT 0)");
        run("CREATE TABLE IF NOT EXISTS memberships(member INTEGER PRIMARY KEY, start TEXT, finish TEXT, paid REAL, frozen INT DEFAULT 0)");
        run("CREATE TABLE IF NOT EXISTS classes(id INTEGER PRIMARY KEY, name TEXT, capacity INT, start TEXT, cancelled INT DEFAULT 0)");
        run("CREATE TABLE IF NOT EXISTS bookings(id INTEGER PRIMARY KEY, member INT, class INT, status TEXT, rating INT)");
        run("CREATE TABLE IF NOT EXISTS fees(member INT, amount REAL)");
    }

    private PreparedStatement prepare(String sql, Object... args) throws SQLException {
        PreparedStatement s = con.prepareStatement(sql);
        for (int i = 0; i < args.length; i++) s.setObject(i + 1, args[i]);
        return s;
    }

    public int run(String sql, Object... args) {
        try (PreparedStatement s = prepare(sql, args)) {
            return s.executeUpdate();
        } catch (SQLException e) { throw new IllegalStateException(e); }
    }

    public List<Map<String, Object>> query(String sql, Object... args) {
        try (PreparedStatement s = prepare(sql, args); ResultSet r = s.executeQuery()) {
            List<Map<String, Object>> rows = new ArrayList<>();
            ResultSetMetaData m = r.getMetaData();
            while (r.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= m.getColumnCount(); i++) row.put(m.getColumnLabel(i), r.getObject(i));
                rows.add(row);
            }
            return rows;
        } catch (SQLException e) { throw new IllegalStateException(e); }
    }
}
