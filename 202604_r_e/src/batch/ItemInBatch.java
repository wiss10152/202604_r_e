package batch;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

public class ItemInBatch {
    public void execute(Db db, String csvPath) {
        // SQLに image_path を追加 (3番目のパラメータ)
        String sqlItem = "INSERT INTO items (category_id, item_name, image_path, price, start_date, end_date, created_by,updated_by) VALUES (?, ?, ?, ?, ?, ?, 'batch_system', 'batch_system')";
        // PostgreSQLのlastval()を使用して直前のitem_idを取得
        String sqlStock = "INSERT INTO stock (item_id, stock, created_by, updated_by) VALUES (lastval(), ?, 'batch_system', 'batch_system')";

        try (Connection conn = DriverManager.getConnection(db.getJdbcUrl(), db.getUser(), db.getPassword());
             BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(csvPath), StandardCharsets.UTF_8))) {
            
            conn.setAutoCommit(false); // トランザクション開始
            String line = br.readLine(); // ヘッダーをスキップ

            try (PreparedStatement psItem = conn.prepareStatement(sqlItem);
                 PreparedStatement psStock = conn.prepareStatement(sqlStock)) {
                
                while ((line = br.readLine()) != null) {
                    // カンマで分割。末尾の空要素も保持するため -1 を指定
                    String[] data = line.split(",", -1);
                    
                    // 1. 分野コード (category_id)
                    psItem.setString(1, data[0].trim());
                    // 2. 商品名 (item_name)
                    psItem.setString(2, data[1].trim());
                    
                    // 3. 商品イメージパス (image_path) - NULL/空ならDBにNULLをセット
                    if (data[2] == null || data[2].trim().isEmpty()) {
                        psItem.setNull(3, java.sql.Types.VARCHAR);
                    } else {
                        psItem.setString(3, data[2].trim());
                    }
                    
                    // 4. 価格 (price)
                    psItem.setInt(4, Integer.parseInt(data[3].trim()));

                    // 5. 販売開始日 (start_date) - 空ならシステム日付をセット
                    if (data[4] == null || data[4].trim().isEmpty()) {
                        psItem.setDate(5, new java.sql.Date(System.currentTimeMillis()));
                    } else {
                        psItem.setDate(5, java.sql.Date.valueOf(data[4].trim()));
                    }

                    // 6. 販売終了日 (end_date) - 空ならNULL
                    if (data[5] == null || data[5].trim().isEmpty()) {
                        psItem.setNull(6, java.sql.Types.DATE);
                    } else {
                        psItem.setDate(6, java.sql.Date.valueOf(data[5].trim()));
                    }
                    
                    psItem.executeUpdate(); 

                    // 7. 在庫数 (stock) - CSVの7番目の項目 (data[6])
                    psStock.setInt(1, Integer.parseInt(data[6].trim()));
                    psStock.executeUpdate();
                }
                conn.commit();
                System.out.println("商品登録バッチが正常に完了しました。");
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        } catch (Exception e) {
            System.err.println("商品登録中にエラーが発生しました。CSVの形式を確認してください。");
            e.printStackTrace();
        }
    }
}