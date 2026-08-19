import java.sql.*;

public class DatabaseManager {
    private static final String URL = "jdbc:sqlite:leave_management.db";
    private static DatabaseManager instance;

    private DatabaseManager() {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("[DB ERROR] SQLite JDBC Driver not found: " + e.getMessage());
        }
        initDatabase();
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    private void initDatabase() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS faculty (" +
                    "faculty_id INTEGER PRIMARY KEY, " +
                    "name TEXT NOT NULL, " +
                    "department TEXT, " +
                    "type TEXT, " +
                    "casual_balance INTEGER, " +
                    "medical_balance INTEGER)");

            stmt.execute("CREATE TABLE IF NOT EXISTS leave_requests (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "faculty_id INTEGER, " +
                    "faculty_name TEXT, " +
                    "leave_type TEXT, " +
                    "leave_days INTEGER, " +
                    "status TEXT, " +
                    "approved_by TEXT)");

            stmt.execute("CREATE TABLE IF NOT EXISTS hr_records (" +
                    "record_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "request_id INTEGER, " +
                    "faculty_id INTEGER, " +
                    "action_taken TEXT, " +
                    "recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            stmt.execute("CREATE TABLE IF NOT EXISTS salary_deductions (" +
                    "deduction_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "request_id INTEGER, " +
                    "faculty_id INTEGER, " +
                    "amount REAL, " +
                    "reason TEXT)");

            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM faculty");
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.execute("INSERT INTO faculty VALUES (101, 'Dr. Anurag', 'Computer Science', 'Permanent', 12, 10)");
                stmt.execute("INSERT INTO faculty VALUES (102, 'Dr. Rahul', 'Information Tech', 'Permanent', 12, 10)");
                stmt.execute("INSERT INTO faculty VALUES (103, 'Prof. Neha', 'Electronics', 'Contract', 6, 0)");
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Initialization failed: " + e.getMessage());
        }
    }

    public int insertLeaveRequest(LeaveRequest req) {
        String sql = "INSERT INTO leave_requests(faculty_id, faculty_name, leave_type, leave_days, status, approved_by) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, req.getFacultyId());
            pstmt.setString(2, req.getFacultyName());
            pstmt.setString(3, req.getLeaveType());
            pstmt.setInt(4, req.getLeaveDays());
            pstmt.setString(5, req.getStatus());
            pstmt.setString(6, "Pending");
            pstmt.executeUpdate();

            ResultSet keys = pstmt.getGeneratedKeys();
            if (keys.next()) {
                int id = keys.getInt(1);
                req.setId(id);
                return id;
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Insert Request failed: " + e.getMessage());
        }
        return -1;
    }

    public void displayAllRequests() {
        String sql = "SELECT * FROM leave_requests";
        System.out.println("\n--- [DATABASE] Leave Requests Table ---");
        System.out.printf("%-5s %-12s %-15s %-15s %-6s %-15s %-15s\n", "ID", "Faculty ID", "Name", "Type", "Days", "Status", "Approved By");
        System.out.println("-----------------------------------------------------------------------------------------");
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("%-5d %-12d %-15s %-15s %-6d %-15s %-15s\n",
                        rs.getInt("id"),
                        rs.getInt("faculty_id"),
                        rs.getString("faculty_name"),
                        rs.getString("leave_type"),
                        rs.getInt("leave_days"),
                        rs.getString("status"),
                        rs.getString("approved_by"));
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Display Requests failed: " + e.getMessage());
        }
    }

    public void displayFaculty() {
        String sql = "SELECT * FROM faculty";
        System.out.println("\n--- [DATABASE] Faculty Balances ---");
        System.out.printf("%-10s %-15s %-18s %-12s %-10s %-10s\n", "FacultyID", "Name", "Department", "Type", "Casual Bal", "Med Bal");
        System.out.println("--------------------------------------------------------------------------------");
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("%-10d %-15s %-18s %-12s %-10d %-10d\n",
                        rs.getInt("faculty_id"),
                        rs.getString("name"),
                        rs.getString("department"),
                        rs.getString("type"),
                        rs.getInt("casual_balance"),
                        rs.getInt("medical_balance"));
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Display Faculty failed: " + e.getMessage());
        }
    }

    public void updateLeaveStatus(int requestId, String newStatus, String approver) {
        String sql = "UPDATE leave_requests SET status = ?, approved_by = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newStatus);
            pstmt.setString(2, approver);
            pstmt.setInt(3, requestId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Update Status failed: " + e.getMessage());
        }
    }

    public void updateFacultyBalance(int facultyId, String leaveType, int days) {
        String col = leaveType.equalsIgnoreCase("Medical Leave") ? "medical_balance" : "casual_balance";
        String sql = "UPDATE faculty SET " + col + " = MAX(0, " + col + " - ?) WHERE faculty_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, days);
            pstmt.setInt(2, facultyId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Update Balance failed: " + e.getMessage());
        }
    }

    public void insertHRRecord(int requestId, int facultyId, String action) {
        String sql = "INSERT INTO hr_records(request_id, faculty_id, action_taken) VALUES (?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, requestId);
            pstmt.setInt(2, facultyId);
            pstmt.setString(3, action);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Insert HR record failed: " + e.getMessage());
        }
    }

    public void insertSalaryDeduction(int requestId, int facultyId, double amount, String reason) {
        String sql = "INSERT INTO salary_deductions(request_id, faculty_id, amount, reason) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, requestId);
            pstmt.setInt(2, facultyId);
            pstmt.setDouble(3, amount);
            pstmt.setString(4, reason);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Insert Deduction failed: " + e.getMessage());
        }
    }

    public void displayHRAndAccountsLogs() {
        System.out.println("\n--- [DATABASE] HR & Accounts Action Logs ---");
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            System.out.println("HR Logs:");
            ResultSet rs1 = stmt.executeQuery("SELECT * FROM hr_records");
            while (rs1.next()) {
                System.out.printf("  [HR Rec #%d] Req ID: %d | Faculty ID: %d | Action: %s | Time: %s\n",
                        rs1.getInt("record_id"), rs1.getInt("request_id"), rs1.getInt("faculty_id"),
                        rs1.getString("action_taken"), rs1.getString("recorded_at"));
            }

            System.out.println("Accounts Deductions:");
            ResultSet rs2 = stmt.executeQuery("SELECT * FROM salary_deductions");
            while (rs2.next()) {
                System.out.printf("  [Deduction #%d] Req ID: %d | Faculty ID: %d | Amount: $%.2f | Reason: %s\n",
                        rs2.getInt("deduction_id"), rs2.getInt("request_id"), rs2.getInt("faculty_id"),
                        rs2.getDouble("amount"), rs2.getString("reason"));
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Display logs failed: " + e.getMessage());
        }
    }

    public boolean deleteLeaveRequest(int requestId) {
        String sql = "DELETE FROM leave_requests WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, requestId);
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Delete failed: " + e.getMessage());
        }
        return false;
    }
}
