package GUI.Settings;

import GUI.Pages.MapDisplay;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * This class handles the settingPanel
 */
public class SettingsTemplate extends JPanel {

    /**
     * Sets up panel transparency, layout, and padding.
     *
     */
    public SettingsTemplate() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    }

    /**
     * This method draws the settingPanel.
     */
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(200, 200, 200, 200));

        RoundRectangle2D roundedRectangle = new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight(), 30, 30);
        g2.fill(roundedRectangle);

        g2.setColor(new Color(255, 255, 255, 250));
        g2.draw(roundedRectangle);

        g2.setColor(new Color(200, 230, 240, 100));
        g2.fill(new RoundRectangle2D.Float(3, 3, getWidth() - 6, getHeight(), 30, 30));

        g2.dispose();
    }

    /**
     * initializes the components of the panel.
     */
    public void initializeComponents() {
    }

    public void setFromTitle(String title) {
    }

    public void setToTitle(String string) {
    }

    /**
     * Regular button factory
     *
     * @param title the name of the button to be displayed
     * @return a base for any button
     */
    protected JButton regButtonCreator(String title) {
        JButton button = new JButton(title);
        button.setFont(new Font("SansSerif", Font.PLAIN, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setBackground(new Color(66, 133, 244));
        button.setForeground(Color.WHITE);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        return button;
    }
}
