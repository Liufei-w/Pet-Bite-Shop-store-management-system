package connectDB;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectDB {
	public static Connection con = null;
	public static ConnectDB instance = new ConnectDB();

	public static ConnectDB getInstance() {
		return instance;
	}

	public synchronized void connect() {


		try {
			if (con == null || con.isClosed() || !con.isValid(2)) {
                if (con != null) con.close();
                con = openConnection();
            }

		} catch (SQLException e) {
			con = null;
            e.printStackTrace();
		}
	}

    public static synchronized Connection getConnection() {
        instance.connect();
        return con;
    }

    public static Connection openConnection() throws SQLException {
        return DriverManager.getConnection(
            System.getenv().getOrDefault("PETBITE_DB_URL", "jdbc:sqlserver://localhost:1433;databaseName=PetBite;encrypt=true;trustServerCertificate=true"),
            System.getenv().getOrDefault("PETBITE_DB_USER", "sa"),
            System.getenv().getOrDefault("PETBITE_DB_PASSWORD", "sapassword"));
    }
}
