import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

public class Task4 {

    public static class ReportDAO {

        private DataSource dataSource;

        public List<ReportEntry> fetchMonthlyReport(String accountId,
                                                    int month, int year)
                                                    throws SQLException {

            // FIX: conn / ps / rs were never closed -> connection leak ->
            // pool exhaustion after a few hours. Wrapped in try-with-resources
            // so they all close automatically. Java closes them in reverse
            // declaration order so the closure goes rs -> ps -> conn.
            try (Connection conn = dataSource.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM report_entries " +
                     "WHERE account_id = ? AND MONTH(entry_date) = ? " +
                     "AND YEAR(entry_date) = ?")) {

                ps.setString(1, accountId);
                ps.setInt(2, month);
                ps.setInt(3, year);

                // FIX: rs needs its own nested try because it depends on
                // params being set on ps first
                try (ResultSet rs = ps.executeQuery()) {
                    List<ReportEntry> entries = new ArrayList<>();
                    while (rs.next()) {
                        entries.add(mapRow(rs));
                    }
                    return entries;
                }
            }
        }

        private ReportEntry mapRow(ResultSet rs) throws SQLException {
            return new ReportEntry();
        }
    }

    static class ReportEntry { }
}
