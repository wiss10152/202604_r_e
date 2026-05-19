package batch.sample;

import java.io.FileWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

public class Mexport {
	public void exportCsv(Db db, String tb, String outcsv) {
		try (
		        FileWriter csvWriter = new FileWriter(outcsv);
	            Connection conn = DriverManager.getConnection(db.getJdbcUrl(), db.getUser(), db.getPassword());
	            Statement stmt = conn.createStatement();
			) {
				ResultSet rs = stmt.executeQuery("SELECT * FROM "+tb+";");
	            ResultSetMetaData meta = rs.getMetaData();
	            int colc = meta.getColumnCount();
	            // Write CSV header
	            for (int i = 1; i <= colc; i++) {
	                csvWriter.append(meta.getColumnName(i));
	                if (i < colc) csvWriter.append(",");
	            }
	            csvWriter.append("\n");
	            // Write data rows
	            while (rs.next()) {
	                for (int i = 1; i <= colc; i++) {
	                    Object value = rs.getObject(i);
	                    String s = formatValue(value, meta.getColumnType(i));
	                    csvWriter.append(s);
	                    if (i < colc) csvWriter.append(",");
	                }
	                csvWriter.append("\n");
	            }
	            System.out.println("CSV file written: " + outcsv);
		} catch (SQLException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private static String formatValue(Object value, int sqlType) {
        if (value == null) {
            return "";
        }
        switch (sqlType) {
            case Types.VARCHAR:
            case Types.CHAR:
            case Types.LONGVARCHAR:
                return "\"" + value.toString().replace("\"", "\"\"") + "\"";
            case Types.DATE:
            case Types.TIME:
            case Types.TIMESTAMP:
                return "\"" + value.toString() + "\"";
            case Types.INTEGER:
            case Types.BIGINT:
            case Types.SMALLINT:
            case Types.TINYINT:
            case Types.FLOAT:
            case Types.DOUBLE:
            case Types.DECIMAL:
            case Types.NUMERIC:
                return value.toString();
            default:
                // Default to string format
                return "\"" + value.toString().replace("\"", "\"\"") + "\"";
        }
    }
}
