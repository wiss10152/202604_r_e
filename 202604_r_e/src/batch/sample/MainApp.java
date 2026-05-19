package batch.sample;

public class MainApp {
	public static void main(String[] args) {
		// TODO 自動生成されたメソッド・スタブ
		if (args==null) {
			System.out.println("[ie] tableName pathCsv");
		}
		Db db = new Db();
		switch (args[0] ) {
		case "i":
			Mimport oi = new Mimport();
			oi.importCsv(db, args[1], args[2]);
			break;
		case "e":
			Mexport oe = new Mexport();
			oe.exportCsv(db, args[1], args[2]);
			break;
		default:
			System.out.println("unkown command");
		}
	}

}
