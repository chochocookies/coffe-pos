package coffeepos.report;

import java.io.InputStream;
import java.sql.Connection;
import java.util.Map;

/**
 * JasperReports adapter.
 * Uses reflection so the base project compiles in NetBeans before Jasper JARs
 * are added. Add JasperReports libraries to enable report execution.
 */
public class ReportService {
    public void print(String template, Map<String, Object> params) throws Exception {
        print(template, params, ReportConnection.getConnection());
    }

    public void print(String template, Map<String, Object> params, Connection connection) throws Exception {
        InputStream stream = getClass().getResourceAsStream("/coffeepos/report/templates/" + template);
        if (stream == null) throw new IllegalArgumentException("Template tidak ditemukan: " + template);
        try {
            Class<?> compileManager = Class.forName("net.sf.jasperreports.engine.JasperCompileManager");
            Class<?> fillManager = Class.forName("net.sf.jasperreports.engine.JasperFillManager");
            Class<?> viewer = Class.forName("net.sf.jasperreports.view.JasperViewer");
            Object report = compileManager.getMethod("compileReport", InputStream.class).invoke(null, stream);
            Object print = fillManager.getMethod("fillReport", Class.forName("net.sf.jasperreports.engine.JasperReport"), Map.class, Connection.class).invoke(null, report, params, connection);
            viewer.getMethod("viewReport", Class.forName("net.sf.jasperreports.engine.JasperPrint"), boolean.class).invoke(null, print, false);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("JasperReports belum ditambahkan ke Libraries NetBeans.", e);
        } finally {
            stream.close();
        }
    }
}
