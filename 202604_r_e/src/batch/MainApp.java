package batch;

public class MainApp {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: java batch.MainApp [BatchName] [FilePath/Option]");
            System.out.println("BatchNames: item_in (商品登録), item_del (商品削除), rev_total (売上集計)");
            return;
        }

        Db db = new Db();
        String batchName = args[0];
        String param = args[1]; // ファイルパスまたは出力パス

        switch (batchName) {
            case "item_in":
                ItemInBatch itemIn = new ItemInBatch();
                itemIn.execute(db, param);
                break;
            case "item_del":
                ItemDelBatch itemDel = new ItemDelBatch();
                itemDel.execute(db, param);
                break;
            case "rev_total":
                RevenueTotalBatch revTotal = new RevenueTotalBatch();
                revTotal.execute(db, param);
                break;
            default:
                System.out.println("Unknown batch name: " + batchName);
        }
    }
}