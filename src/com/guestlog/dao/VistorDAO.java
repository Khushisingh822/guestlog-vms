package com.guestlog.dao;

import com.guestlog.model.Visitor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * VisitorDAO – Data Access Object
 * GuestLog Visitor Management System
 *
 * Handles all JDBC database operations for the {@link Visitor} model.
 * Every method acquires its own connection from {@link DBConnection}
 * and closes all resources in a finally block to prevent leaks.
 *
 * MySQL DDL (run once to create the target table):
 * <pre>
 * CREATE DATABASE IF NOT EXISTS guestlog_db
 *     CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
 *
 * USE guestlog_db;
 *
 * CREATE TABLE IF NOT EXISTS visitors (
 *     id             BIGINT        NOT NULL AUTO_INCREMENT,
 *     visitor_id     VARCHAR(20)   NOT NULL UNIQUE,
 *     full_name      VARCHAR(120)  NOT NULL,
 *     mobile_number  VARCHAR(15)   NOT NULL,
 *     email          VARCHAR(120),
 *     gender         VARCHAR(30),
 *     address        TEXT,
 *     department     VARCHAR(100),
 *     course         VARCHAR(100),
 *     branch         VARCHAR(100),
 *     qualification  VARCHAR(100),
 *     percentage     VARCHAR(20),
 *     purpose        VARCHAR(100),
 *     person_to_meet VARCHAR(120),
 *     visit_date     VARCHAR(20),
 *     visit_time     VARCHAR(20),
 *     status         VARCHAR(20)   NOT NULL DEFAULT 'Active',
 *     created_at     TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
 *     PRIMARY KEY (id)
 * ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
 * </pre>
 */
public class VisitorDAO {

    // =========================================================================
    //  CONSTANTS
    // =========================================================================

    private static final Logger LOG = Logger.getLogger(VisitorDAO.class.getName());

    /** Name of the database table managed by this DAO. */
    private static final String TABLE = "visitors";

    // ── SQL statements ────────────────────────────────────────────────────────

    private static final String SQL_INSERT =
        "INSERT INTO " + TABLE + " " +
        "(visitor_id, full_name, mobile_number, email, gender, address, " +
        " department, course, branch, qualification, percentage, " +
        " purpose, person_to_meet, visit_date, visit_time, status) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_SELECT_ALL =
        "SELECT * FROM " + TABLE + " ORDER BY id DESC";

    private static final String SQL_SELECT_BY_ID =
        "SELECT * FROM " + TABLE + " WHERE visitor_id = ?";

    private static final String SQL_SELECT_BY_MOBILE =
        "SELECT * FROM " + TABLE + " WHERE mobile_number = ?";

    private static final String SQL_SELECT_BY_NAME =
        "SELECT * FROM " + TABLE + " WHERE LOWER(full_name) LIKE ?";

    private static final String SQL_SELECT_BY_DEPT =
        "SELECT * FROM " + TABLE + " WHERE LOWER(department) LIKE ?";

    private static final String SQL_SELECT_BY_DATE =
        "SELECT * FROM " + TABLE + " WHERE visit_date = ?";

    private static final String SQL_SELECT_BY_STATUS =
        "SELECT * FROM " + TABLE + " WHERE status = ?";

    private static final String SQL_UPDATE =
        "UPDATE " + TABLE + " SET " +
        "full_name = ?, mobile_number = ?, email = ?, gender = ?, " +
        "address = ?, department = ?, course = ?, branch = ?, " +
        "qualification = ?, percentage = ?, purpose = ?, " +
        "person_to_meet = ?, visit_date = ?, visit_time = ?, status = ? " +
        "WHERE visitor_id = ?";

    private static final String SQL_UPDATE_STATUS =
        "UPDATE " + TABLE + " SET status = ? WHERE visitor_id = ?";

    private static final String SQL_DELETE =
        "DELETE FROM " + TABLE + " WHERE visitor_id = ?";

    private static final String SQL_COUNT_ALL =
        "SELECT COUNT(*) AS total FROM " + TABLE;

    private static final String SQL_COUNT_TODAY =
        "SELECT COUNT(*) AS total FROM " + TABLE +
        " WHERE visit_date = ?";

    private static final String SQL_NEXT_ID =
        "SELECT COALESCE(MAX(CAST(SUBSTRING(visitor_id, 3) AS UNSIGNED)), 1000) + 1 " +
        "AS next_id FROM " + TABLE;

    // =========================================================================
    //  WRITE OPERATIONS
    // =========================================================================

    /**
     * Inserts a new visitor record into the {@code visitors} table.
     *
     * <p>If the {@code visitor}'s {@code visitorId} is null or blank, a new
     * sequential ID is generated automatically (e.g. "V-1001").</p>
     *
     * @param visitor the {@link Visitor} object to persist; must not be null
     * @return {@code true} if the row was inserted successfully,
     *         {@code false} otherwise
     * @throws IllegalArgumentException if {@code visitor} is null
     */
    public boolean registerVisitor(Visitor visitor) {

        if (visitor == null) {
            throw new IllegalArgumentException("Visitor must not be null.");
        }

        // Auto-generate visitorId when absent
        if (visitor.getVisitorId() == null || visitor.getVisitorId().trim().isEmpty()) {
            visitor.setVisitorId(generateVisitorId());
        }

        Connection        conn = null;
        PreparedStatement ps   = null;
        boolean           ok   = false;

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);                   // begin transaction

            ps = conn.prepareStatement(SQL_INSERT);
            bindInsert(ps, visitor);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                conn.commit();                           // commit on success
                ok = true;
                LOG.info("Visitor registered: " + visitor.getVisitorId()
                         + " – " + visitor.getFullName());
            } else {
                conn.rollback();
                LOG.warning("Insert affected 0 rows for visitor: "
                            + visitor.getVisitorId());
            }

        } catch (SQLException ex) {
            rollbackQuietly(conn);
            LOG.log(Level.SEVERE,
                    "SQL error while registering visitor ["
                    + visitor.getVisitorId() + "]: " + ex.getMessage(), ex);
        } catch (Exception ex) {
            rollbackQuietly(conn);
            LOG.log(Level.SEVERE,
                    "Unexpected error while registering visitor: "
                    + ex.getMessage(), ex);
        } finally {
            closeResources(ps, null, conn);
        }

        return ok;
    }

    /**
     * Updates an existing visitor record identified by {@code visitorId}.
     *
     * @param visitor the {@link Visitor} with updated field values
     * @return {@code true} if exactly one row was updated, {@code false} otherwise
     */
    public boolean updateVisitor(Visitor visitor) {

        if (visitor == null || visitor.getVisitorId() == null) {
            throw new IllegalArgumentException(
                "Visitor and visitorId must not be null for an update.");
        }

        Connection        conn = null;
        PreparedStatement ps   = null;
        boolean           ok   = false;

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            ps = conn.prepareStatement(SQL_UPDATE);
            // Columns 1-15
            ps.setString( 1,  nullSafe(visitor.getFullName()));
            ps.setString( 2,  nullSafe(visitor.getMobileNumber()));
            ps.setString( 3,  nullSafe(visitor.getEmail()));
            ps.setString( 4,  nullSafe(visitor.getGender()));
            ps.setString( 5,  nullSafe(visitor.getAddress()));
            ps.setString( 6,  nullSafe(visitor.getDepartment()));
            ps.setString( 7,  nullSafe(visitor.getCourse()));
            ps.setString( 8,  nullSafe(visitor.getBranch()));
            ps.setString( 9,  nullSafe(visitor.getQualification()));
            ps.setString(10,  nullSafe(visitor.getPercentage()));
            ps.setString(11,  nullSafe(visitor.getPurpose()));
            ps.setString(12,  nullSafe(visitor.getPersonToMeet()));
            ps.setString(13,  nullSafe(visitor.getVisitDate()));
            ps.setString(14,  nullSafe(visitor.getVisitTime()));
            ps.setString(15,  nullSafe(visitor.getStatus()));
            // WHERE clause
            ps.setString(16,  visitor.getVisitorId());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                conn.commit();
                ok = true;
                LOG.info("Visitor updated: " + visitor.getVisitorId());
            } else {
                conn.rollback();
                LOG.warning("Update found no matching visitor: " + visitor.getVisitorId());
            }

        } catch (SQLException ex) {
            rollbackQuietly(conn);
            LOG.log(Level.SEVERE,
                    "SQL error while updating visitor ["
                    + visitor.getVisitorId() + "]: " + ex.getMessage(), ex);
        } finally {
            closeResources(ps, null, conn);
        }

        return ok;
    }

    /**
     * Updates only the {@code status} field of a visitor record.
     *
     * @param visitorId the unique visitor identifier
     * @param newStatus the new status value, e.g. "Done", "Cancelled"
     * @return {@code true} if the status was updated, {@code false} otherwise
     */
    public boolean updateStatus(String visitorId, String newStatus) {

        if (visitorId == null || visitorId.trim().isEmpty()) {
            throw new IllegalArgumentException("visitorId must not be null or blank.");
        }

        Connection        conn = null;
        PreparedStatement ps   = null;
        boolean           ok   = false;

        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(SQL_UPDATE_STATUS);
            ps.setString(1, newStatus);
            ps.setString(2, visitorId);

            ok = ps.executeUpdate() > 0;
            if (ok) LOG.info("Status updated to '" + newStatus + "' for: " + visitorId);

        } catch (SQLException ex) {
            LOG.log(Level.SEVERE,
                    "SQL error updating status for [" + visitorId + "]: "
                    + ex.getMessage(), ex);
        } finally {
            closeResources(ps, null, conn);
        }

        return ok;
    }

    /**
     * Deletes a visitor record permanently by its unique ID.
     *
     * @param visitorId the unique visitor identifier to delete
     * @return {@code true} if the row was deleted, {@code false} otherwise
     */
    public boolean deleteVisitor(String visitorId) {

        if (visitorId == null || visitorId.trim().isEmpty()) {
            throw new IllegalArgumentException("visitorId must not be null or blank.");
        }

        Connection        conn = null;
        PreparedStatement ps   = null;
        boolean           ok   = false;

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            ps = conn.prepareStatement(SQL_DELETE);
            ps.setString(1, visitorId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                conn.commit();
                ok = true;
                LOG.info("Visitor deleted: " + visitorId);
            } else {
                conn.rollback();
                LOG.warning("Delete found no matching visitor: " + visitorId);
            }

        } catch (SQLException ex) {
            rollbackQuietly(conn);
            LOG.log(Level.SEVERE,
                    "SQL error deleting visitor [" + visitorId + "]: "
                    + ex.getMessage(), ex);
        } finally {
            closeResources(ps, null, conn);
        }

        return ok;
    }

    // =========================================================================
    //  READ OPERATIONS
    // =========================================================================

    /**
     * Retrieves all visitor records, ordered by most recent first.
     *
     * @return a {@link List} of {@link Visitor} objects; empty list if none
     */
    public List<Visitor> getAllVisitors() {

        List<Visitor>     list = new ArrayList<>();
        Connection        conn = null;
        PreparedStatement ps   = null;
        ResultSet         rs   = null;

        try {
            conn = DBConnection.getConnection();
            ps   = conn.prepareStatement(SQL_SELECT_ALL);
            rs   = ps.executeQuery();

            while (rs.next()) {
                list.add(mapRow(rs));
            }
            LOG.info("getAllVisitors() returned " + list.size() + " records.");

        } catch (SQLException ex) {
            LOG.log(Level.SEVERE,
                    "SQL error in getAllVisitors(): " + ex.getMessage(), ex);
        } finally {
            closeResources(ps, rs, conn);
        }

        return list;
    }

    /**
     * Retrieves a single visitor by their unique ID.
     *
     * @param visitorId the unique visitor identifier, e.g. "V-1001"
     * @return the matching {@link Visitor}, or {@code null} if not found
     */
    public Visitor getVisitorById(String visitorId) {

        if (visitorId == null || visitorId.trim().isEmpty()) return null;

        Connection        conn    = null;
        PreparedStatement ps      = null;
        ResultSet         rs      = null;
        Visitor           visitor = null;

        try {
            conn = DBConnection.getConnection();
            ps   = conn.prepareStatement(SQL_SELECT_BY_ID);
            ps.setString(1, visitorId.trim());
            rs   = ps.executeQuery();

            if (rs.next()) {
                visitor = mapRow(rs);
            }

        } catch (SQLException ex) {
            LOG.log(Level.SEVERE,
                    "SQL error in getVisitorById(" + visitorId + "): "
                    + ex.getMessage(), ex);
        } finally {
            closeResources(ps, rs, conn);
        }

        return visitor;
    }

    /**
     * Retrieves visitors whose mobile number matches exactly.
     *
     * @param mobileNumber the 10-digit mobile number to search
     * @return matching {@link Visitor} objects; empty list if none
     */
    public List<Visitor> getVisitorsByMobile(String mobileNumber) {

        List<Visitor>     list = new ArrayList<>();
        if (mobileNumber == null || mobileNumber.trim().isEmpty()) return list;

        Connection        conn = null;
        PreparedStatement ps   = null;
        ResultSet         rs   = null;

        try {
            conn = DBConnection.getConnection();
            ps   = conn.prepareStatement(SQL_SELECT_BY_MOBILE);
            ps.setString(1, mobileNumber.trim());
            rs   = ps.executeQuery();

            while (rs.next()) list.add(mapRow(rs));

        } catch (SQLException ex) {
            LOG.log(Level.SEVERE,
                    "SQL error in getVisitorsByMobile(): " + ex.getMessage(), ex);
        } finally {
            closeResources(ps, rs, conn);
        }

        return list;
    }

    /**
     * Full-text search on visitor name (case-insensitive, partial match).
     *
     * @param nameQuery the name fragment to search for
     * @return matching {@link Visitor} objects; empty list if none
     */
    public List<Visitor> searchByName(String nameQuery) {

        List<Visitor>     list = new ArrayList<>();
        if (nameQuery == null || nameQuery.trim().isEmpty()) return list;

        Connection        conn = null;
        PreparedStatement ps   = null;
        ResultSet         rs   = null;

        try {
            conn = DBConnection.getConnection();
            ps   = conn.prepareStatement(SQL_SELECT_BY_NAME);
            ps.setString(1, "%" + nameQuery.trim().toLowerCase() + "%");
            rs   = ps.executeQuery();

            while (rs.next()) list.add(mapRow(rs));
            LOG.info("searchByName('" + nameQuery + "') found " + list.size() + " records.");

        } catch (SQLException ex) {
            LOG.log(Level.SEVERE,
                    "SQL error in searchByName(): " + ex.getMessage(), ex);
        } finally {
            closeResources(ps, rs, conn);
        }

        return list;
    }

    /**
     * Searches visitors by department name (case-insensitive, partial match).
     *
     * @param department the department fragment to search for
     * @return matching {@link Visitor} objects; empty list if none
     */
    public List<Visitor> searchByDepartment(String department) {

        List<Visitor>     list = new ArrayList<>();
        if (department == null || department.trim().isEmpty()) return list;

        Connection        conn = null;
        PreparedStatement ps   = null;
        ResultSet         rs   = null;

        try {
            conn = DBConnection.getConnection();
            ps   = conn.prepareStatement(SQL_SELECT_BY_DEPT);
            ps.setString(1, "%" + department.trim().toLowerCase() + "%");
            rs   = ps.executeQuery();

            while (rs.next()) list.add(mapRow(rs));

        } catch (SQLException ex) {
            LOG.log(Level.SEVERE,
                    "SQL error in searchByDepartment(): " + ex.getMessage(), ex);
        } finally {
            closeResources(ps, rs, conn);
        }

        return list;
    }

    /**
     * Retrieves all visitors for a specific visit date.
     *
     * @param visitDate the date string in dd/MM/yyyy format
     * @return matching {@link Visitor} objects; empty list if none
     */
    public List<Visitor> getVisitorsByDate(String visitDate) {

        List<Visitor>     list = new ArrayList<>();
        if (visitDate == null || visitDate.trim().isEmpty()) return list;

        Connection        conn = null;
        PreparedStatement ps   = null;
        ResultSet         rs   = null;

        try {
            conn = DBConnection.getConnection();
            ps   = conn.prepareStatement(SQL_SELECT_BY_DATE);
            ps.setString(1, visitDate.trim());
            rs   = ps.executeQuery();

            while (rs.next()) list.add(mapRow(rs));

        } catch (SQLException ex) {
            LOG.log(Level.SEVERE,
                    "SQL error in getVisitorsByDate(): " + ex.getMessage(), ex);
        } finally {
            closeResources(ps, rs, conn);
        }

        return list;
    }

    /**
     * Retrieves all visitors filtered by status.
     *
     * @param status one of "Active", "Done", "Cancelled", "Pending"
     * @return matching {@link Visitor} objects; empty list if none
     */
    public List<Visitor> getVisitorsByStatus(String status) {

        List<Visitor>     list = new ArrayList<>();
        if (status == null || status.trim().isEmpty()) return list;

        Connection        conn = null;
        PreparedStatement ps   = null;
        ResultSet         rs   = null;

        try {
            conn = DBConnection.getConnection();
            ps   = conn.prepareStatement(SQL_SELECT_BY_STATUS);
            ps.setString(1, status.trim());
            rs   = ps.executeQuery();

            while (rs.next()) list.add(mapRow(rs));

        } catch (SQLException ex) {
            LOG.log(Level.SEVERE,
                    "SQL error in getVisitorsByStatus(): " + ex.getMessage(), ex);
        } finally {
            closeResources(ps, rs, conn);
        }

        return list;
    }

    // =========================================================================
    //  AGGREGATE / COUNT OPERATIONS
    // =========================================================================

    /**
     * Returns the total number of visitor records in the database.
     *
     * @return total visitor count, or {@code -1} on error
     */
    public int getTotalVisitorCount() {
        return runCount(SQL_COUNT_ALL, null);
    }

    /**
     * Returns the number of visitors registered for today's date.
     *
     * @return today's visitor count, or {@code -1} on error
     */
    public int getTodayVisitorCount() {
        String today = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
        return runCount(SQL_COUNT_TODAY, today);
    }

    // =========================================================================
    //  PRIVATE HELPERS
    // =========================================================================

    /**
     * Binds all insert parameters to the given {@link PreparedStatement}.
     */
    private void bindInsert(PreparedStatement ps, Visitor v) throws SQLException {
        ps.setString( 1, nullSafe(v.getVisitorId()));
        ps.setString( 2, nullSafe(v.getFullName()));
        ps.setString( 3, nullSafe(v.getMobileNumber()));
        ps.setString( 4, nullSafe(v.getEmail()));
        ps.setString( 5, nullSafe(v.getGender()));
        ps.setString( 6, nullSafe(v.getAddress()));
        ps.setString( 7, nullSafe(v.getDepartment()));
        ps.setString( 8, nullSafe(v.getCourse()));
        ps.setString( 9, nullSafe(v.getBranch()));
        ps.setString(10, nullSafe(v.getQualification()));
        ps.setString(11, nullSafe(v.getPercentage()));
        ps.setString(12, nullSafe(v.getPurpose()));
        ps.setString(13, nullSafe(v.getPersonToMeet()));
        ps.setString(14, nullSafe(v.getVisitDate()));
        ps.setString(15, nullSafe(v.getVisitTime()));
        ps.setString(16, nullSafe(v.getStatus()));
    }

    /**
     * Maps a single {@link ResultSet} row to a {@link Visitor} instance.
     */
    private Visitor mapRow(ResultSet rs) throws SQLException {
        Visitor v = new Visitor();
        v.setVisitorId(rs.getString("visitor_id"));
        v.setFullName(rs.getString("full_name"));
        // Mobile number stored as plain string – no validation on read
        String mobile = rs.getString("mobile_number");
        if (mobile != null && mobile.matches("\\d{10}")) {
            v.setMobileNumber(mobile);
        }
        v.setEmail(safeSet(rs, "email"));
        v.setGender(rs.getString("gender"));
        v.setAddress(rs.getString("address"));
        v.setDepartment(rs.getString("department"));
        v.setCourse(rs.getString("course"));
        v.setBranch(rs.getString("branch"));
        v.setQualification(rs.getString("qualification"));
        v.setPercentage(rs.getString("percentage"));
        v.setPurpose(rs.getString("purpose"));
        v.setPersonToMeet(rs.getString("person_to_meet"));
        v.setVisitDate(rs.getString("visit_date"));
        v.setVisitTime(rs.getString("visit_time"));
        v.setStatus(rs.getString("status"));
        v.setCreatedAt(rs.getString("created_at"));
        return v;
    }

    /**
     * Executes a COUNT query and returns the integer result.
     *
     * @param sql   the COUNT SQL string (one column aliased "total")
     * @param param optional single bind parameter (may be null)
     * @return the count value, or {@code -1} on error
     */
    private int runCount(String sql, String param) {
        Connection        conn  = null;
        PreparedStatement ps    = null;
        ResultSet         rs    = null;
        int               count = -1;

        try {
            conn = DBConnection.getConnection();
            ps   = conn.prepareStatement(sql);
            if (param != null) ps.setString(1, param);
            rs   = ps.executeQuery();
            if (rs.next()) count = rs.getInt("total");

        } catch (SQLException ex) {
            LOG.log(Level.SEVERE,
                    "SQL error in runCount(): " + ex.getMessage(), ex);
        } finally {
            closeResources(ps, rs, conn);
        }

        return count;
    }

    /**
     * Generates the next sequential visitor ID by querying the database.
     * Falls back to a timestamp-based ID if the query fails.
     *
     * @return a unique visitor ID string, e.g. "V-1001"
     */
    private String generateVisitorId() {
        Connection        conn = null;
        PreparedStatement ps   = null;
        ResultSet         rs   = null;
        String            id   = "V-" + System.currentTimeMillis() % 100_000;

        try {
            conn = DBConnection.getConnection();
            ps   = conn.prepareStatement(SQL_NEXT_ID);
            rs   = ps.executeQuery();
            if (rs.next()) {
                id = "V-" + rs.getLong("next_id");
            }
        } catch (SQLException ex) {
            LOG.log(Level.WARNING,
                    "Could not generate sequential ID; using fallback: " + id, ex);
        } finally {
            closeResources(ps, rs, conn);
        }

        return id;
    }

    /**
     * Rolls back the given connection silently (swallows any secondary exception).
     */
    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try { conn.rollback(); }
            catch (SQLException ex) {
                LOG.log(Level.WARNING, "Rollback failed: " + ex.getMessage(), ex);
            }
        }
    }

    /**
     * Closes a {@link PreparedStatement}, {@link ResultSet}, and
     * {@link Connection} in the correct order, suppressing any exceptions.
     */
    private void closeResources(PreparedStatement ps, ResultSet rs, Connection conn) {
        if (rs   != null) try { rs.close();   } catch (SQLException ex) { LOG.warning("RS close error: "   + ex.getMessage()); }
        if (ps   != null) try { ps.close();   } catch (SQLException ex) { LOG.warning("PS close error: "   + ex.getMessage()); }
        if (conn != null) try { conn.close();  } catch (SQLException ex) { LOG.warning("Conn close error: " + ex.getMessage()); }
    }

    /**
     * Returns an empty string instead of null – prevents accidental
     * NullPointerExceptions when binding {@link PreparedStatement} parameters.
     */
    private String nullSafe(String value) {
        return (value != null) ? value : "";
    }

    /**
     * Reads a nullable column from a {@link ResultSet} without triggering
     * the setter validation in {@link Visitor} (e.g. for email).
     */
    private String safeSet(ResultSet rs, String col) throws SQLException {
        String val = rs.getString(col);
        return (val != null) ? val : "";
    }

    // =========================================================================
    //  INNER CLASS  –  DBConnection  (self-contained fallback)
    // =========================================================================

    /**
     * DBConnection – JDBC connection factory.
     *
     * <p>This inner class is provided so that {@code VisitorDAO} compiles and
     * runs as a single file.  In a real project, replace this with your
     * project-level {@code com.guestlog.db.DBConnection} class and remove this
     * inner class entirely.</p>
     *
     * <p>Set the four constants below to match your MySQL environment:</p>
     * <ul>
     *   <li>{@code URL}      – JDBC URL including database name</li>
     *   <li>{@code USER}     – MySQL username</li>
     *   <li>{@code PASSWORD} – MySQL password</li>
     * </ul>
     */
    public static class DBConnection {

        /** JDBC URL pointing to the GuestLog database. */
        private static final String URL      = "jdbc:mysql://localhost:3306/guestlog_db"
                                             + "?useSSL=false"
                                             + "&serverTimezone=Asia/Kolkata"
                                             + "&allowPublicKeyRetrieval=true"
                                             + "&characterEncoding=UTF-8";

        /** MySQL login username. */
        private static final String USER     = "root";

        /** MySQL login password. */
        private static final String PASSWORD = "your_password_here";

        /** JDBC driver class name. */
        private static final String DRIVER   = "com.mysql.cj.jdbc.Driver";

        private static final Logger DB_LOG   = Logger.getLogger(DBConnection.class.getName());

        /** Private constructor – static utility class. */
        private DBConnection() {}

        static {
            try {
                Class.forName(DRIVER);
                DB_LOG.info("MySQL JDBC driver loaded: " + DRIVER);
            } catch (ClassNotFoundException ex) {
                DB_LOG.log(Level.SEVERE,
                        "MySQL JDBC driver not found. Add mysql-connector-j to the classpath.", ex);
            }
        }

        /**
         * Returns a new {@link Connection} from the configured data source.
         *
         * @return a live JDBC connection
         * @throws SQLException if the connection cannot be established
         */
        public static Connection getConnection() throws SQLException {
            return java.sql.DriverManager.getConnection(URL, USER, PASSWORD);
        }

        /**
         * Tests the connection and prints the result to standard output.
         * Useful for quick environment verification.
         *
         * @return {@code true} if the connection succeeded, {@code false} otherwise
         */
        public static boolean testConnection() {
            try (Connection c = getConnection()) {
                boolean ok = c != null && !c.isClosed();
                System.out.println("[DBConnection] Connection test: " + (ok ? "SUCCESS" : "FAILED"));
                return ok;
            } catch (SQLException ex) {
                System.err.println("[DBConnection] Connection test FAILED: " + ex.getMessage());
                return false;
            }
        }
    }

    // =========================================================================
    //  MAIN  –  Standalone demo / quick test
    // =========================================================================

    /**
     * Demonstrates all DAO operations with a sample visitor record.
     *
     * <p><strong>Prerequisites before running:</strong></p>
     * <ol>
     *   <li>MySQL server is running on localhost:3306.</li>
     *   <li>Database {@code guestlog_db} and table {@code visitors} exist
     *       (use the DDL at the top of this file).</li>
     *   <li>{@code mysql-connector-j-*.jar} is on the classpath.</li>
     *   <li>The {@code DBConnection} constants above are set correctly.</li>
     * </ol>
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {

        System.out.println("=================================================");
        System.out.println("  GuestLog – VisitorDAO Self-Test");
        System.out.println("=================================================\n");

        // ── Test DB connectivity ──────────────────────────────────────────
        System.out.println("[Step 0] Testing database connectivity...");
        boolean connected = DBConnection.testConnection();
        if (!connected) {
            System.err.println("Database unreachable. Exiting test.");
            System.err.println("Hint: Check DBConnection constants and ensure MySQL is running.");
            return;
        }

        VisitorDAO dao = new VisitorDAO();

        // ── INSERT ────────────────────────────────────────────────────────
        System.out.println("\n[Step 1] Registering a new visitor...");
        Visitor v = new Visitor();
        // No visitorId set – auto-generated by registerVisitor()
        v.setFullName("Rahul Kumar Sharma");
        v.setMobileNumber("9876543210");
        v.setEmail("rahul.sharma@example.com");
        v.setGender("Male");
        v.setAddress("123, MG Road, Raipur, Chhattisgarh 492001");
        v.setDepartment("Computer Science");
        v.setCourse("B.Tech");
        v.setBranch("CSE – AI & ML");
        v.setQualification("12th (PCM)");
        v.setPercentage("87.50");
        v.setPurpose("Admission Enquiry");
        v.setPersonToMeet("Dr. Ramesh Kumar – HOD, CSE");
        v.setVisitDate(new SimpleDateFormat("dd/MM/yyyy").format(new Date()));
        v.setVisitTime(new SimpleDateFormat("hh:mm a").format(new Date()));
        v.setStatus("Active");

        boolean inserted = dao.registerVisitor(v);
        System.out.println("Insert result : " + (inserted ? "SUCCESS" : "FAILED"));
        System.out.println("Assigned ID   : " + v.getVisitorId());

        // ── SELECT BY ID ──────────────────────────────────────────────────
        System.out.println("\n[Step 2] Fetching visitor by ID: " + v.getVisitorId());
        Visitor found = dao.getVisitorById(v.getVisitorId());
        if (found != null) {
            System.out.println("Found  : " + found.toSummary());
        } else {
            System.out.println("Visitor not found.");
        }

        // ── UPDATE STATUS ─────────────────────────────────────────────────
        System.out.println("\n[Step 3] Updating status to 'Done'...");
        boolean updated = dao.updateStatus(v.getVisitorId(), "Done");
        System.out.println("Status update : " + (updated ? "SUCCESS" : "FAILED"));

        // ── SEARCH BY NAME ────────────────────────────────────────────────
        System.out.println("\n[Step 4] Searching by name 'Rahul'...");
        List<Visitor> results = dao.searchByName("Rahul");
        System.out.println("Results found : " + results.size());
        for (Visitor r : results) System.out.println("  → " + r.toSummary());

        // ── SEARCH BY DEPARTMENT ──────────────────────────────────────────
        System.out.println("\n[Step 5] Searching by department 'Computer'...");
        List<Visitor> deptResults = dao.searchByDepartment("Computer");
        System.out.println("Results found : " + deptResults.size());

        // ── COUNT ─────────────────────────────────────────────────────────
        System.out.println("\n[Step 6] Counting records...");
        System.out.println("Total visitors : " + dao.getTotalVisitorCount());
        System.out.println("Today visitors : " + dao.getTodayVisitorCount());

        // ── GET ALL ───────────────────────────────────────────────────────
        System.out.println("\n[Step 7] Fetching all visitors...");
        List<Visitor> all = dao.getAllVisitors();
        System.out.println("Total fetched  : " + all.size());

        // ── UPDATE FULL RECORD ────────────────────────────────────────────
        System.out.println("\n[Step 8] Updating full record...");
        if (found != null) {
            found.setPurpose("Fee Submission");
            found.setPersonToMeet("Accounts Office");
            boolean fullUpdate = dao.updateVisitor(found);
            System.out.println("Full update    : " + (fullUpdate ? "SUCCESS" : "FAILED"));
        }

        // ── DELETE ────────────────────────────────────────────────────────
        System.out.println("\n[Step 9] Deleting visitor: " + v.getVisitorId());
        boolean deleted = dao.deleteVisitor(v.getVisitorId());
        System.out.println("Delete result  : " + (deleted ? "SUCCESS" : "FAILED"));

        // ── VERIFY DELETION ───────────────────────────────────────────────
        System.out.println("\n[Step 10] Verifying deletion...");
        Visitor afterDel = dao.getVisitorById(v.getVisitorId());
        System.out.println("Post-delete fetch: " + (afterDel == null ? "null (correct)" : "STILL EXISTS (unexpected)"));

        System.out.println("\n=================================================");
        System.out.println("  VisitorDAO self-test complete.");
        System.out.println("=================================================");
    }
}
