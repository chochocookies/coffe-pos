package coffeepos.component;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/**
 * Rounded Panel Component
 * Panel dengan sudut membulat (rounded corners)
 * 
 * @author CoffeePOS
 * @version 1.0
 */
public class RoundedPanel extends JPanel {
    
    private int cornerRadius;
    private Color shadowColor;
    private boolean drawShadow;
    
    public RoundedPanel() {
        this(15);
    }
    
    public RoundedPanel(int radius) {
        super();
        this.cornerRadius = radius;
        this.shadowColor = new Color(0, 0, 0, 30);
        this.drawShadow = true;
        setOpaque(false);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw shadow
        if (drawShadow) {
            g2.setColor(shadowColor);
            g2.fillRoundRect(3, 3, getWidth() - 4, getHeight() - 4, cornerRadius, cornerRadius);
        }
        
        // Draw background
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 4, cornerRadius, cornerRadius);
        
        g2.dispose();
        super.paintComponent(g);
    }
    
    public int getCornerRadius() { return cornerRadius; }
    public void setCornerRadius(int cornerRadius) { this.cornerRadius = cornerRadius; repaint(); }
    
    public boolean isDrawShadow() { return drawShadow; }
    public void setDrawShadow(boolean drawShadow) { this.drawShadow = drawShadow; repaint(); }
}
