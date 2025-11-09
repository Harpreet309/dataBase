import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import org.testng.Assert;
import org.testng.annotations.*;
import java.sql.*;

public class StudentDBTest {

    ExtentReports extent;
    ExtentTest test;
    @BeforeSuite
    public void setupReport() {
        extent = ReportManager.getReportInstance();
    }

    @BeforeClass
    public void setup() throws SQLException {
        test = extent.createTest("Setup - Create Table");
        try (Connection conn = database.getConnection();
             Statement stmt = conn.createStatement()) {
            String createTableSQL = "CREATE TABLE IF NOT EXISTS Students (" +
                    "ID INT PRIMARY KEY, " +
                    "Name VARCHAR(50), " +
                    "Score INT, " +
                    "Address VARCHAR(100))";
            stmt.executeUpdate(createTableSQL);
            test.pass("Table Created successfully");
        } catch (Exception e) {
            test.fail("Unable to create table");
        }
    }

    @Test(priority = 1)
    public void insertData() throws SQLException {
        test = extent.createTest("Insert Data in Table");
        try (Connection conn = database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     "INSERT INTO Students (ID, Name, Score, Address) VALUES (?, ?, ?, ?)")) {
            pstmt.setInt(1, 1);
            pstmt.setString(2, "John Doe");
            pstmt.setInt(3, 85);
            pstmt.setString(4, "123 Main St");
            int rows = pstmt.executeUpdate();
            Assert.assertEquals(rows, 1, "Insert should affect 1 row");
            test.pass("Data Inserted Successfully");
        } catch (Exception e) {
            test.fail("Unable to Insert Data in Table");
        }
    }

    @Test(priority = 2)
    public void fetchAndValidateData() throws SQLException {
        test = extent.createTest("Validate - Assert Values in Table");
        try (Connection conn = database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM Students WHERE ID = 1")) {
            Assert.assertTrue(rs.next(), "Record should exist");
            Assert.assertEquals(rs.getString("Name"), "John Doe");
            Assert.assertEquals(rs.getInt("Score"), 85);
            Assert.assertEquals(rs.getString("Address"), "123 Main St");
            test.pass("Data Asserted Successfully");
        } catch (Exception e) {
            test.fail("Expected data is not equals to actual data");
        }
    }

    @AfterClass
    public void cleanup() throws SQLException {
        test = extent.createTest("Cleanup - Drop Table");
        try (Connection conn = database.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DROP TABLE Students");
            test.pass("Table Deleted Successfully");
        } catch( SQLException e) {
            test.fail("Table is still present");
        }
    }


    @AfterSuite
    public void tearDownReport() {
        extent.flush(); // ✅ This writes the report to disk
    }

}
