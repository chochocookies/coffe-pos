package coffeepos.report;
import coffeepos.config.DatabaseConnection;
import java.sql.Connection;
public class ReportConnection { private ReportConnection(){} public static Connection getConnection(){ return DatabaseConnection.getInstance().getConnection(); } }
