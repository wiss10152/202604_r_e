package batch;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

public class ItemDelBatch {
    public void execute(Db db, String csvPath) {
        // 基本のSQL（開始日がある場合）
        String sqlFull = "UPDATE items SET is_deleted = 1, updated_by= 'batch_system',updated_at = CURRENT_TIMESTAMP "
                       + "WHERE category_id = ? AND item_name = ? AND price = ? AND start_date = ? AND end_date IS NOT DISTINCT FROM ? AND is_deleted = 0";
        
        // 開始日が指定されていない場合のSQL
        String sqlNoDate = "UPDATE items SET is_deleted = 1, updated_at = CURRENT_TIMESTAMP "
                         + "WHERE category_id = ? AND item_name = ? AND price = ? AND is_deleted = 0";

        int totalDeleted = 0;

        try (Connection conn = DriverManager.getConnection(db.getJdbcUrl(), db.getUser(), db.getPassword());
             BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(csvPath), StandardCharsets.UTF_8))) {

            conn.setAutoCommit(false);
            String line = br.readLine(); // ヘッダーをスキップ

            try (PreparedStatement psFull = conn.prepareStatement(sqlFull);
                 PreparedStatement psNoDate = conn.prepareStatement(sqlNoDate)) {
                
                while ((line = br.readLine()) != null) {
                    String[] data = line.split(",", -1);
                    if (data.length < 7) continue; // ItemIn用のCSV形式（7列）を想定

                    String catId = data[0].trim();
                    String name = data[1].trim();
                    int price = Integer.parseInt(data[3].trim());
                    String startDate = data[4].trim();
                    String endDate = data[5].trim();

                    if (startDate.isEmpty()) {
                        // 開始日がない場合は、カテゴリ・名前・価格のみで検索
                        psNoDate.setString(1, catId);
                        psNoDate.setString(2, name);
                        psNoDate.setInt(3, price);
                        psNoDate.addBatch();
                    } else {
                        // 開始日がある場合は、販売期間（開始・終了）を条件に含める
                        psFull.setString(1, catId);
                        psFull.setString(2, name);
                        psFull.setInt(3, price);
                        psFull.setDate(4, java.sql.Date.valueOf(startDate));
                        
                        // 終了日の処理（IS NOT DISTINCT FROM を使うことでNULL同士の比較を可能にする）
                        if (endDate.isEmpty()) {
                            psFull.setNull(5, java.sql.Types.DATE);
                        } else {
                            psFull.setDate(5, java.sql.Date.valueOf(endDate));
                        }
                        psFull.addBatch();
                    }
                }
                
                // バッチ実行と削除件数のカウント
                for (int count : psNoDate.executeBatch()) {
                    if (count > 0) totalDeleted += count;
                }
                for (int count : psFull.executeBatch()) {
                    if (count > 0) totalDeleted += count;
                }

                conn.commit();
                System.out.println("商品削除バッチ完了（実際に " + totalDeleted + " 件の商品を削除しました）");
                
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        } catch (Exception e) {
            System.err.println("商品削除中にエラーが発生しました。");
            e.printStackTrace();
        }
    }
}