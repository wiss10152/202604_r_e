package batch.sample;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Mimport {
	public void importCsv(Db db, String tb, String inCsv) {
        try (
        		BufferedReader br = new BufferedReader(new FileReader(inCsv));
                Connection conn = DriverManager.getConnection(db.getJdbcUrl(), db.getUser(), db.getPassword());

        	) {
            String hd = br.readLine();
            if (hd == null) {
                System.out.println("Empty file.");
                return;
            }
            String[] colnms = parseCsvLine(hd);
            List<Integer> types = new ArrayList<Integer>();
            for (int i=0; i<colnms.length; i++) {
            	String[] nms = colnms[i].split(":");
            	if (nms.length>=2) {
            		colnms[i] = nms[0];
            		switch (nms[1]) {
            		case "Timestamp":
            			types.add(Types.TIMESTAMP);
            			break;
                    default:
                    	types.add(null);
                    	break;
            		}
            	} else {
            		types.add(null);
            	}
            }
            System.out.println("Headers: " + Arrays.toString(colnms));

            StringBuilder phd = new StringBuilder();
            for (int i = 0; i < colnms.length-1; i++) {
                phd.append("?");
                phd.append(", ");
            }
            phd.append("?");
            String insertSQL = "INSERT INTO "+tb+" ("+
            String.join(", ", colnms)+") VALUES ("+phd+")";
            PreparedStatement insertStmt = conn.prepareStatement(insertSQL);

            String line;
            while ((line = br.readLine()) != null) {
                String[] fields = parseCsvLine(line);
                for (int i = 0; i < fields.length; i++) {
                    String field = fields[i];
                    String colnm = colnms[i];

                    if (field.startsWith("\"") && field.endsWith("\"")) {
                        String sqlString = field.substring(1, field.length() - 1).replace("\"\"", "\"");
                        System.out.printf("SetString for column '%s': '%s'%n", colnm, sqlString);
                        if (types.get(i)==null) {
                            insertStmt.setString(i+1,sqlString);
                        } else {
                            insertStmt.setObject(i+1,sqlString, types.get(i));
                        }
                    } else {
                        try {
                            int sqlInt = Integer.parseInt(field);
                            System.out.printf("SetInt for column '%s': %d%n", colnm, sqlInt);
                            insertStmt.setInt(i+1,sqlInt);
                        } catch (NumberFormatException e) {
                            System.out.printf("Invalid int in column '%s': %s%n", colnm, field);
                            throw e;
                        }
                    }
                }
                insertStmt.addBatch();
            }
            insertStmt.executeBatch();
            System.out.println("Data inserted successfully into table: "+tb);
        } catch (IOException | SQLException e) {
            e.printStackTrace();
        }
    }
	   // Simple CSV parser that handles quoted fields with commas
    private static String[] parseCsvLine(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '\"') {
                inQuotes = !inQuotes;
                sb.append(ch);
            } else if (ch == ',' && !inQuotes) {
                tokens.add(sb.toString().trim());
                sb.setLength(0);
            } else {
                sb.append(ch);
            }
        }
        tokens.add(sb.toString().trim());
        return tokens.toArray(new String[0]);
    }
	
}
