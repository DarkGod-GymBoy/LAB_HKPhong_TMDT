package week_01;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DbConfig {
    private static String server, database, user;
    private static int port;
    private static char[] password;
    private DbConfig() { }

    public static synchronized void set(String server, int port, String database, String user, char[] password) {
        if (server.isBlank() || database.isBlank() || user.isBlank())
            throw new IllegalArgumentException("Server, Database và User không được để trống.");
        if (port < 1 || port > 65535) throw new IllegalArgumentException("Port phải nằm trong khoảng 1 - 65535.");
        clear();
        DbConfig.server = server.trim();
        DbConfig.port = port;
        DbConfig.database = database.trim();
        DbConfig.user = user.trim();
        DbConfig.password = password.clone();
    }
    public static synchronized void clear() {
        if (password != null) java.util.Arrays.fill(password, '\0');
        server = database = user = null;
        password = null;
        port = 0;
    }
    public static synchronized boolean isReady() { return server != null; }

    public static synchronized Connection open() throws SQLException {
        if (!isReady()) throw new SQLException("Chưa cấu hình SQL Server. Hãy mở form Kết nối SQL Server và bấm Test Connection.");
        String url = "jdbc:sqlserver://" + server + ":" + port + ";databaseName=" + database
                + ";encrypt=true;trustServerCertificate=true;loginTimeout=5";
        return DriverManager.getConnection(url, user, new String(password));
    }
    public static String test() throws SQLException {
        try (Connection con = open()) {
            DatabaseMetaData md = con.getMetaData();
            return "Kết nối thành công: " + md.getDatabaseProductName() + " " + md.getDatabaseProductVersion()
                    + " - database " + con.getCatalog();
        }
    }
}
