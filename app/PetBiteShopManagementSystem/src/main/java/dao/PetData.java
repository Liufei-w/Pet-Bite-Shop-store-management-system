
package dao;

import connectDB.ConnectDB;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

/** Tiện ích JDBC cho các DAO khách hàng, thú cưng và chăm sóc. */
public final class PetData {

    private PetData() {
    }

    @FunctionalInterface
    public interface Work<T> {
        T run(Connection connection) throws SQLException;
    }

    // Lấy kết nối từ ConnectDB của nhóm
    private static Connection getConnection() throws SQLException {
        Connection connection = ConnectDB.getConnection();

        if (connection == null || connection.isClosed()) {
            throw new SQLException("Không thể kết nối cơ sở dữ liệu.");
        }

        return connection;
    }

    // Xử lý giao dịch cơ sở dữ liệu
    public static <T> T tx(Work<T> work) {
        try {
            Connection connection = getConnection();

            synchronized (connection) {
                boolean oldAutoCommit = connection.getAutoCommit();
                int oldIsolation = connection.getTransactionIsolation();

                if (!oldAutoCommit) {
                    throw new IllegalStateException(
                            "Kết nối đang thực hiện giao dịch khác.");
                }

                boolean transactionStarted = false;
                boolean transactionFinished = false;

                try {
                    connection.setTransactionIsolation(
                            Connection.TRANSACTION_SERIALIZABLE);

                    connection.setAutoCommit(false);
                    transactionStarted = true;

                    T result = work.run(connection);
                    connection.commit();
                    transactionFinished = true;

                    return result;

                } catch (SQLException | RuntimeException exception) {
                    if (transactionStarted) {
                        try {
                            connection.rollback();
                            transactionFinished = true;
                        } catch (SQLException rollbackException) {
                            exception.addSuppressed(rollbackException);
                        }
                    }

                    throw exception;

                } finally {
                    // Khôi phục cấu hình khi giao dịch đã kết thúc
                    if (!transactionStarted || transactionFinished) {
                        connection.setAutoCommit(oldAutoCommit);
                        connection.setTransactionIsolation(oldIsolation);
                    }
                }
            }

        } catch (SQLException exception) {
            throw failure(exception);
        }
    }

    public static RuntimeException failure(SQLException exception) {
        int code = exception.getErrorCode();

        if (code == 2601 || code == 2627) {
            return new IllegalArgumentException(
                    "Dữ liệu bị trùng (mã hoặc số điện thoại).",
                    exception);
        }

        if (code == 547) {
            return new IllegalArgumentException(
                    "Dữ liệu vi phạm ràng buộc hoặc đang được tham chiếu.",
                    exception);
        }

        return new IllegalStateException(
                "Lỗi cơ sở dữ liệu: " + exception.getMessage(),
                exception);
    }

    public static PreparedStatement prepare(
            Connection connection, String sql, Object... args)
            throws SQLException {

        PreparedStatement statement = connection.prepareStatement(sql);

        try {
            for (int i = 0; i < args.length; i++) {
                statement.setObject(i + 1, args[i]);
            }

            return statement;

        } catch (SQLException exception) {
            try {
                statement.close();
            } catch (SQLException closeException) {
                exception.addSuppressed(closeException);
            }

            throw exception;
        }
    }

    // Truy vấn danh sách dữ liệu
    public static ArrayList<Object[]> rows(String sql, Object... args) {
        try {
            Connection connection = getConnection();

            synchronized (connection) {
                try (PreparedStatement statement =
                             prepare(connection, sql, args);
                     ResultSet result = statement.executeQuery()) {

                    ArrayList<Object[]> list = new ArrayList<>();
                    int columns = result.getMetaData().getColumnCount();

                    while (result.next()) {
                        Object[] row = new Object[columns];

                        for (int i = 0; i < columns; i++) {
                            row[i] = result.getObject(i + 1);
                        }

                        list.add(row);
                    }

                    return list;
                }
            }

        } catch (SQLException exception) {
            throw failure(exception);
        }
    }

    public static int update(
            Connection connection, String sql, Object... args)
            throws SQLException {

        try (PreparedStatement statement =
                     prepare(connection, sql, args)) {

            return statement.executeUpdate();
        }
    }

    public static boolean exists(
            Connection connection, String sql, Object... args)
            throws SQLException {

        try (PreparedStatement statement =
                     prepare(connection, sql, args);
             ResultSet result = statement.executeQuery()) {

            return result.next();
        }
    }

    public static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    // Sinh mã tự động theo ngày
    public static String next(
            Connection connection,
            String table,
            String column,
            String prefix) throws SQLException {

        boolean valid =
                ("KhachHang".equals(table)
                        && "maKH".equals(column)
                        && "KH".equals(prefix))

                || ("ThuCung".equals(table)
                        && "maThuCung".equals(column)
                        && "TC".equals(prefix))

                || ("LichHen".equals(table)
                        && "maLichHen".equals(column)
                        && "LH".equals(prefix))

                || ("LichSuChamSoc".equals(table)
                        && "maLS".equals(column)
                        && "LS".equals(prefix));

        require(valid, "Bảng hoặc tiền tố sinh mã không hợp lệ.");

        String start = prefix + LocalDate.now().format(
                DateTimeFormatter.ofPattern("yyMMdd"));

        String sql = "SELECT MAX(" + column + ") FROM " + table
                + " WITH (UPDLOCK,HOLDLOCK) WHERE "
                + column + " LIKE ?";

        try (PreparedStatement statement =
                     prepare(connection, sql, start + "%");
             ResultSet result = statement.executeQuery()) {

            result.next();

            String max = result.getString(1);

            int number = max == null
                    ? 1
                    : Integer.parseInt(max.substring(start.length())) + 1;

            require(number <= 999, "Hết số thứ tự trong ngày.");

            return start + String.format(Locale.ROOT, "%03d", number);
        }
    }

    // Kiểm tra dữ liệu văn bản
    public static String text(
            String value, int max, boolean required) {

        String normalized = value == null ? "" : value.trim();

        require(!required || !normalized.isEmpty(),
                "Không được bỏ trống trường bắt buộc.");

        require(normalized.length() <= max,
                "Dữ liệu vượt quá " + max + " ký tự.");

        return normalized.isEmpty() ? null : normalized;
    }

    // Kiểm tra cân nặng thú cưng
    public static BigDecimal weight(String value, boolean required) {
        String normalized = text(value, 20, required);

        if (normalized == null) {
            return null;
        }

        try {
            BigDecimal weight =
                    new BigDecimal(normalized.replace(',', '.'));

            require(weight.signum() > 0
                            && weight.compareTo(
                                    new BigDecimal("999.99")) <= 0
                            && weight.stripTrailingZeros().scale() <= 2,
                    "Cân nặng phải từ 0.01 đến 999.99 kg, tối đa 2 số lẻ.");

            return weight;

        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Cân nặng không hợp lệ.", exception);
        }
    }
}
