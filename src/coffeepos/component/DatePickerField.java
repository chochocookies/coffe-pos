package coffeepos.component;

import coffeepos.utils.AppConstants;
import coffeepos.utils.UIStyler;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Input tanggal dengan kalender popup (klik ikon kalender di kanan field).
 * Pengganti ringan untuk JCalendar tanpa perlu tambahan library eksternal --
 * cukup java.time bawaan JDK. Nilai teks selalu format yyyy-MM-dd supaya
 * langsung cocok dipakai java.sql.Date.valueOf(...).
 */
public class DatePickerField extends JPanel {

    private static final Locale ID = new Locale("id", "ID");
    private final JTextField field;
    private LocalDate selected;

    public DatePickerField(LocalDate initial) {
        selected = initial != null ? initial : LocalDate.now();
        setOpaque(false);
        setLayout(new BorderLayout(6, 0));

        field = new JTextField(selected.toString());
        UIStyler.styleTextField(field);

        JButton calendarBtn = new JButton();
        calendarBtn.setPreferredSize(new Dimension(36, 34));
        calendarBtn.setFocusPainted(false);
        calendarBtn.setBorderPainted(false);
        calendarBtn.setContentAreaFilled(true);
        calendarBtn.setBackground(AppConstants.BUTTON);
        calendarBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        calendarBtn.putClientProperty("FlatLaf.style", "arc: " + AppConstants.BORDER_RADIUS + ";");
        calendarBtn.setIcon(IconPainter.icon("calendar", 16, Color.WHITE));

        add(field, BorderLayout.CENTER);
        add(calendarBtn, BorderLayout.EAST);

        calendarBtn.addActionListener(e -> openPopup());
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                sync();
            }
        });
    }

    private void sync() {
        try {
            selected = LocalDate.parse(field.getText().trim());
        } catch (Exception ignored) {
            // biarkan nilai lama kalau format belum benar; validasi akhir tetap di form
        }
    }

    /** Nilai tanggal terkini (hasil parse field, atau tanggal terakhir yang valid). */
    public LocalDate getDate() {
        sync();
        return selected;
    }

    public String getText() {
        return field.getText();
    }

    public void setDate(LocalDate date) {
        selected = date;
        field.setText(date.toString());
    }

    private void openPopup() {
        sync();
        JPopupMenu popup = new JPopupMenu();
        popup.setBorder(BorderFactory.createLineBorder(AppConstants.SECONDARY));
        JPanel container = new JPanel(new BorderLayout());
        popup.add(container);
        fillMonth(container, popup, YearMonth.from(selected));
        popup.pack();
        popup.show(this, 0, getHeight() + 2);
    }

    private void fillMonth(JPanel container, JPopupMenu popup, YearMonth month) {
        container.removeAll();

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(AppConstants.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setPreferredSize(new Dimension(250, 226));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JButton prev = navButton("\u2039");
        JButton next = navButton("\u203A");
        String monthName = month.getMonth().getDisplayName(TextStyle.FULL, ID);
        JLabel title = new JLabel(capitalize(monthName) + " " + month.getYear(), SwingConstants.CENTER);
        title.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 13));
        title.setForeground(AppConstants.SIDEBAR);
        header.add(prev, BorderLayout.WEST);
        header.add(title, BorderLayout.CENTER);
        header.add(next, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 7, 2, 2));
        grid.setOpaque(false);
        for (String d : new String[]{"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"}) {
            JLabel l = new JLabel(d, SwingConstants.CENTER);
            l.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 10));
            l.setForeground(AppConstants.BUTTON);
            grid.add(l);
        }

        LocalDate first = month.atDay(1);
        int startOffset = first.getDayOfWeek().getValue() - 1;
        for (int i = 0; i < startOffset; i++) grid.add(new JLabel(""));
        LocalDate today = LocalDate.now();
        for (int day = 1; day <= month.lengthOfMonth(); day++) {
            LocalDate date = month.atDay(day);
            boolean isSelected = date.equals(selected);
            boolean isToday = date.equals(today);
            JButton dayBtn = new JButton(String.valueOf(day));
            dayBtn.setFocusPainted(false);
            dayBtn.setBorderPainted(!isSelected && isToday);
            dayBtn.setFont(new Font(AppConstants.FONT_FAMILY, isSelected ? Font.BOLD : Font.PLAIN, 11));
            dayBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            dayBtn.setMargin(new java.awt.Insets(2, 2, 2, 2));
            if (isSelected) {
                dayBtn.setContentAreaFilled(true);
                dayBtn.setBackground(AppConstants.PRIMARY);
                dayBtn.setForeground(Color.WHITE);
            } else {
                dayBtn.setContentAreaFilled(false);
                dayBtn.setForeground(AppConstants.SIDEBAR);
                if (isToday) dayBtn.setBorder(BorderFactory.createLineBorder(AppConstants.PRIMARY));
            }
            dayBtn.putClientProperty("FlatLaf.style", "arc: 999; margin: 2,2,2,2;");
            dayBtn.addActionListener(e -> {
                selected = date;
                field.setText(date.toString());
                popup.setVisible(false);
            });
            grid.add(dayBtn);
        }
        panel.add(grid, BorderLayout.CENTER);
        container.add(panel, BorderLayout.CENTER);

        prev.addActionListener(e -> {
            fillMonth(container, popup, month.minusMonths(1));
            popup.pack();
        });
        next.addActionListener(e -> {
            fillMonth(container, popup, month.plusMonths(1));
            popup.pack();
        });

        container.revalidate();
        container.repaint();
    }

    private JButton navButton(String symbol) {
        JButton b = new JButton(symbol);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 15));
        b.setForeground(AppConstants.PRIMARY);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private String capitalize(String s) {
        return s == null || s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }
}
