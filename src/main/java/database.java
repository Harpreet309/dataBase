import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class database {

    private static final String URL = ConfigReader.getProperty("db.url"); // DB URL
    private static final String USER = ConfigReader.getProperty("db.username");// DB username
    private static final String PASSWORD = ConfigReader.getProperty("db.password"); // DB password

    // ✅ This method creates the connection using the above details
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

}
