package GUI.Pages;

import java.awt.*;
import java.io.IOException;
import java.sql.SQLException;
import javax.swing.*;

import Algorithms.RoutingEngine;

/**
 * Base frame to display different pages of the app
 */
public class BaseUI extends JFrame {
    private static final String CARD_MAIN     = "MAIN";
    private static final String CARD_TESTING  = "TESTING";
    
    /** The container that actually swaps pages */
    private final JPanel cardContainer;
    private final CardLayout cardLayout;
    
    /** One instance of every page */
    private final MapDisplay mapDisplay;
    private final TestLoad   testLoad;
    
    /**
     * Initializes the main UI, loading database or map page depending on DB path.
     *
     * @throws SQLException if DB operations fail.
     * @throws IOException  if IO operations fail.
     */
    public BaseUI() throws SQLException, IOException {
        
        // Build individual pages
        new RoutingEngine().guiRun("data/data.zip");
        mapDisplay = new MapDisplay();
        testLoad   = new TestLoad();

        // Card layout that can flip between any page
        cardLayout    = new CardLayout();
        cardContainer = new JPanel(cardLayout);
        cardContainer.add(mapDisplay, CARD_MAIN);
        cardContainer.add(testLoad,   CARD_TESTING);

        // Top navigation bar 
        JPanel navBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        JButton mainBtn    = new JButton("Main");
        JButton testingBtn = new JButton("Testing");

        // Action listeners flip the card we want
        mainBtn.addActionListener(e -> {
            cardLayout.show(cardContainer, CARD_MAIN);
            mainBtn.setEnabled(false);       // disable selected
            testingBtn.setEnabled(true);
        });
        testingBtn.addActionListener(e -> {
            cardLayout.show(cardContainer, CARD_TESTING);
            testingBtn.setEnabled(false);
            mainBtn.setEnabled(true);
        });

        // Initialise button states based on the page we just selected
        mainBtn.setEnabled(false);
        testingBtn.setEnabled(true);

        navBar.add(mainBtn);
        navBar.add(testingBtn);

        // Frame‑level settings
        setLayout(new BorderLayout());
        add(navBar, BorderLayout.NORTH);
        add(cardContainer, BorderLayout.CENTER);

        setTitle("Maps");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }
}
