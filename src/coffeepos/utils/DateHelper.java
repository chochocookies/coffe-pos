package coffeepos.utils;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Date Helper Utility
 * Format tanggal dan waktu
 * 
 * @author CoffeePOS
 * @version 1.0
 */
public class DateHelper {
    
    public static final String FORMAT_DATE = "dd-MM-yyyy";
    public static final String FORMAT_TIME = "HH:mm:ss";
    public static final String FORMAT_DATETIME = "dd-MM-yyyy HH:mm:ss";
    public static final String FORMAT_DATE_DISPLAY = "dd MMMM yyyy";
    
    public static String getCurrentDate() {
        return new SimpleDateFormat(FORMAT_DATE).format(new Date());
    }
    
    public static String getCurrentTime() {
        return new SimpleDateFormat(FORMAT_TIME).format(new Date());
    }
    
    public static String getCurrentDateTime() {
        return new SimpleDateFormat(FORMAT_DATETIME).format(new Date());
    }
    
    public static String getDisplayDate() {
        return new SimpleDateFormat(FORMAT_DATE_DISPLAY).format(new Date());
    }
    
    public static String formatDate(Date date, String format) {
        if (date == null) return "";
        return new SimpleDateFormat(format).format(date);
    }
}
