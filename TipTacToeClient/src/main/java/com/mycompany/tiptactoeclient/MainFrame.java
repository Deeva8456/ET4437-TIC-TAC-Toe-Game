/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.tiptactoeclient;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 *
 * @author super
 */
public class MainFrame extends JFrame {
    
private static final Color BACKGROUND = Color.decode("#1E2430");
private static final Color X_COLOR = Color.decode("#4FC3F7");
private static final Color O_COLOR = Color.decode("#FF8A65");
private static final Color BACKGROUND_CELL = Color.decode("#2B3242");
private static final Color DIMMED_CELL = Color.decode("#3C465C");
private static final Color TEXT = Color.decode("#E2E8F0");

    private final WebServiceClient client;
    private final int userId;
    private final String username;
    private final GameController gameController;
    private final GameCleanup gameCleanup;
    private boolean refreshing = false;
    private boolean gameActionRunning = false;

    private JTable gamesTable;
    private DefaultTableModel tableModel;

    private JButton createButton;
    private JButton joinButton;
    private JButton scoresButton;
    private JButton leaderboardButton;
    private JButton refreshButton;

    public MainFrame(WebServiceClient client, int userId, String username) {
        this.client = client;
        this.userId = userId;
        this.username = username;
        this.gameController = new GameController(client);
        this.gameCleanup = new GameCleanup(client);

        setTitle("Tic Tac Toe - Main Menu");
        setSize(750, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(BACKGROUND);
        ((JComponent)getContentPane()).setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        JLabel welcomeLabel = new JLabel("Welcome " + username, SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 22));
        welcomeLabel.setForeground(X_COLOR);
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(5,0,15,0));
        add(welcomeLabel, BorderLayout.NORTH);

        String[] columns = {
            "Game ID", "Created By", "Created At"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        gamesTable = new JTable(tableModel);
        gamesTable.setBackground(BACKGROUND_CELL);
        gamesTable.setForeground(TEXT);
        gamesTable.setFont(new Font("Arial", Font.BOLD, 14));
        gamesTable.setRowHeight(32);
        gamesTable.setGridColor(DIMMED_CELL);
        gamesTable.setSelectionForeground(TEXT);
        gamesTable.setFillsViewportHeight(true);
        gamesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        javax.swing.table.DefaultTableCellRenderer headerRenderer = new javax.swing.table.DefaultTableCellRenderer();
        headerRenderer.setBackground(DIMMED_CELL);
        headerRenderer.setForeground(TEXT);
        headerRenderer.setFont(new Font("Arial", Font.BOLD, 14));
        headerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        headerRenderer.setOpaque(true);
        headerRenderer.setBorder(BorderFactory.createLineBorder(BACKGROUND_CELL));
        gamesTable.getTableHeader().setDefaultRenderer(headerRenderer);
        gamesTable.getTableHeader().setPreferredSize(new Dimension(0,32));
        gamesTable.getTableHeader().setReorderingAllowed(false);
       JScrollPane scrollPane = new JScrollPane(gamesTable);
       scrollPane.setBackground(BACKGROUND);
       scrollPane.getViewport().setBackground(BACKGROUND_CELL);
        scrollPane.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(DIMMED_CELL),
                "Available Games",javax.swing.border.TitledBorder.LEFT,javax.swing.border.TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 14),TEXT)
                );
        add(scrollPane, BorderLayout.CENTER);

        createButton = new JButton("Create Game");
        joinButton = new JButton("Join Game");
        scoresButton = new JButton("My Scores");
        leaderboardButton = new JButton("Leaderboard");
        refreshButton = new JButton("Refresh");
        styleButton(createButton, X_COLOR, BACKGROUND);
        styleButton(joinButton, O_COLOR, BACKGROUND);
        styleButton(scoresButton, DIMMED_CELL, TEXT);
        styleButton(leaderboardButton, DIMMED_CELL, TEXT);
        styleButton(refreshButton, DIMMED_CELL, TEXT);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER,10,5));
        
        buttonPanel.setBackground(BACKGROUND);
        buttonPanel.add(createButton);
        buttonPanel.add(joinButton);
        buttonPanel.add(scoresButton);
        buttonPanel.add(leaderboardButton);
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> refreshGames());
        createButton.addActionListener(e -> createGame());
        joinButton.addActionListener(e -> joinGame());
        scoresButton.addActionListener(e -> {
            new ScoreFrame(username).setVisible(true);
        });
        leaderboardButton.addActionListener(e -> {
            new LeaderboardFrame().setVisible(true);
        });
        refreshGames();

        Timer cleanupTimer = new Timer(15000, e -> refreshGames());
        cleanupTimer.start();
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                cleanupTimer.stop();
            }
        });

    }
    
    private void styleButton(JButton button, Color background,Color foreground){
    button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
    button.setBackground(background);
    button.setForeground(foreground);
    button.setFont(new Font("Arial", Font.BOLD, 13));
    button.setOpaque(true);
    button.setContentAreaFilled(true);
    button.setBorderPainted(false);
    button.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
    button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void refreshGames() {
        if (refreshing || gameActionRunning) {
            return;
        }

        refreshing = true;
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                gameCleanup.deleteExpiredGames(userId);

                return client.showOpenGames();
            }

            @Override
            protected void done() {
                try {
                    String result = get();
                    OpenGamesParser.populateTable(result, tableModel);
                } catch (Exception e) {
                    System.err.println("Could not refresh games: " + e.getMessage());
                } finally {
                    refreshing = false;
                }
            }
        };
        worker.execute();
    }

    private void setGameActionRunning(boolean running) {

        gameActionRunning = running;
        createButton.setEnabled(!running);
        joinButton.setEnabled(!running);
        refreshButton.setEnabled(!running);

    }

    private void createGame() {

        if (gameActionRunning) {
            return;
        }

        setGameActionRunning(true);

        SwingWorker<Integer, Void> worker = new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() {

                return gameController.createGame(userId);
            }

            @Override
            protected void done() {

                try {
                    int gameId = get();

                    new GameWindow(gameId, userId, 1);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(MainFrame.this, "Could not create game:" + e.getMessage(), "error", JOptionPane.ERROR_MESSAGE);
                } finally {

                    setGameActionRunning(false);
                    refreshGames();
                }
            }
        };
        worker.execute();
    }

    private void joinGame() {

        if (gameActionRunning) {
            return;
        }

        int selectedRow = gamesTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "please select a game first");
            return;
        }

        int gameId = Integer.parseInt(gamesTable.getValueAt(selectedRow, 0).toString());

        String creator = gamesTable.getValueAt(selectedRow, 1).toString();

        if (creator.equalsIgnoreCase(username)) {
            JOptionPane.showMessageDialog(this, "you cannot join your own game");
            return;
        }
        setGameActionRunning(true);
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {

                gameController.joinGame(userId, gameId);
                return null;
            }

            @Override
            protected void done() {

                try {
                    get();

                    new GameWindow(gameId, userId, 2);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(MainFrame.this, e.getCause() != null ? e.getCause().getMessage() : e.getMessage(),
                            "error", JOptionPane.ERROR_MESSAGE);
                } finally {

                    setGameActionRunning(false);
                    refreshGames();
                }
            }
        };
        worker.execute();

    }

}
