package batch;

import java.io.FileWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class RevenueTotalBatch {
    public void execute(Db db, String outputPath) {
        String sql = "SELECT sales_date, SUM(total) as daily_revenue FROM sales WHERE is_deleted = 0 GROUP BY sales_date ORDER BY sales_date";

        try (Connection conn = DriverManager.getConnection(db.getJdbcUrl(), db.getUser(), db.getPassword());
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql);
             FileWriter fw = new FileWriter(outputPath)) {

            fw.append("sales_date,daily_revenue\n");
            while (rs.next()) {
                fw.append(rs.getDate("sales_date").toString()).append(",")
                  .append(String.valueOf(rs.getLong("daily_revenue"))).append("\n");
            }
            System.out.println("売上集計完了。出力先: " + outputPath);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}