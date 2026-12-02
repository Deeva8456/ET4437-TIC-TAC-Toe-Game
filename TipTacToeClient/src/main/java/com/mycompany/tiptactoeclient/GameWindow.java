package com.mycompany.tiptactoeclient;

/*
 * Person 3's part - the game board window and all the gameplay logic.
 */

import com.tttws.TicTacToeWS;
import com.tttws.TicTacToeWebService;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class GameWindow extends JFrame implements Runnable {

    // web service connection - same pattern as in the spec
    private static TicTacToeWebService service;
    private static TicTacToeWS proxy;

    private int gameId;
    private int userId;
    private int playerNum; // 1 = X (moves first), 2 = O

    private Square[][] buttons = new Square[3][3];
    private int[][] owner = new int[3][3]; // user id that owns each cell, 0 = empty
    private JLabel statusLabel;

    // board colours
    private static final Color BG = new Color(30, 36, 48);
    private static final Color CELL = new Color(43, 50, 66);
    private static final Color CELL_HOVER = new Color(60, 70, 92);
    private static final Color X_COLOR = new Color(79, 195, 247);
    private static final Color O_COLOR = new Color(255, 138, 101);
    private static final Color TEXT = new Color(226, 232, 240);

    // volatile because the polling thread and the EDT both use them
    private volatile boolean myTurn = false;
    private volatile boolean gameOver = false;
    private volatile int moveCount = 0;

    private Thread pollThread;

    // ------------------------------------------------------------------ //

    public GameWindow(int gameId, int userId, int playerNum) {
        this.gameId = gameId;
        this.userId = userId;
        this.playerNum = playerNum;

        service = new TicTacToeWebService();
        proxy = service.getTicTacToeWSPort();

        setTitle("Tic Tac Toe  -  Game " + gameId + "  -  You are " + symbol());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setResizable(false);

        buildUI();

        // stop the polling thread when the player closes the window
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (pollThread != null) pollThread.interrupt();
                dispose();
            }
        });

        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        startGame();
    }

    // ------------------------------------------------------------------ //

    // Builds the header, the status label and the 3x3 grid
    private void buildUI() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG);

        // header with the game number and our symbol
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG);
        header.setBorder(BorderFactory.createEmptyBorder(14, 18, 4, 18));

        JLabel title = new JLabel("Game " + gameId);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(TEXT);
        header.add(title, BorderLayout.WEST);

        JLabel badge = new JLabel("You are " + symbol(), SwingConstants.CENTER);
        badge.setFont(new Font("SansSerif", Font.BOLD, 14));
        badge.setForeground(playerNum == 1 ? X_COLOR : O_COLOR);
        header.add(badge, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        statusLabel = new JLabel("Loading...", SwingConstants.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        statusLabel.setForeground(TEXT);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 10, 12, 10));
        add(statusLabel, BorderLayout.SOUTH);

        JPanel grid = new JPanel(new GridLayout(3, 3, 8, 8));
        grid.setBackground(BG);
        grid.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 18));

        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                Square cell = new Square();

                // x = column, y = row (matches Appendix A coordinates)
                final int col = x, row = y;
                cell.addActionListener(e -> squareClicked(col, row));

                buttons[y][x] = cell;
                grid.add(cell);
            }
        }
        add(grid, BorderLayout.CENTER);
    }

    // One square of the board - rounded cell with a big symbol
    private class Square extends JButton {

        private boolean hover = false;
        private boolean clickable = false;
        private boolean highlighted = false;
        private Color highlightColor = X_COLOR;

        Square() {
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setPreferredSize(new Dimension(110, 110));
            setFont(new Font("SansSerif", Font.BOLD, 56));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        // Puts a symbol on the square, or clears it
        void setSymbol(String s, Color colour) {
            setText(s);
            setForeground(colour);
            repaint();
        }

        // Only free squares on our turn can be clicked
        void setClickable(boolean on) {
            clickable = on;
            setCursor(new Cursor(on ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            repaint();
        }

        // Marks a winning square so paintComponent can draw emphasis.
        void setHighlighted(boolean on, Color color) {
            highlighted = on;
            if (color != null) {
                highlightColor = color;
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            Color base = clickable && hover ? CELL_HOVER : CELL;
            if (highlighted) {
                base = new Color(
                        (base.getRed() + highlightColor.getRed()) / 2,
                        (base.getGreen() + highlightColor.getGreen()) / 2,
                        (base.getBlue() + highlightColor.getBlue()) / 2
                );
            }

            g2.setColor(base);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

            if (highlighted) {
                g2.setStroke(new BasicStroke(4f));
                g2.setColor(highlightColor);
                g2.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 20, 20);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Called once after the window opens - loads the board and decides whose turn it is
    private void startGame() {
        String board = proxy.getBoard(gameId);

        if (board.startsWith("ERROR")) {
            updateFromServer(""); // no moves yet, empty board
        } else {
            updateFromServer(board);
        }

        // the creator deletes the game if nobody joins in 15 minutes
        if (playerNum == 1) {
            startAutoDelete();
        }

        if (!myTurn) {
            startPolling();
        }
    }

    // Creator only: delete the game if nobody joined within 15 minutes
    private void startAutoDelete() {
        Thread t = new Thread(() -> {
            try {
                Thread.sleep(15 * 60 * 1000); // wait 15 minutes
            } catch (InterruptedException e) {
                return; // window closed, nothing to do
            }

            // -1 means the game is still waiting for a second player
            String state = proxy.getGameState(gameId).trim();
            if (state.equals("-1")) {
                proxy.deleteGame(gameId, userId);
                if (pollThread != null) pollThread.interrupt();
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(GameWindow.this,
                            "Nobody joined this game, so it was deleted.");
                    dispose();
                });
            }
        });
        t.setDaemon(true); // does not keep the program alive
        t.start();
    }

    // The player clicked a square
    private void squareClicked(int x, int y) {
        if (!myTurn || gameOver) {
            return;
        }

        String result = proxy.takeSquare(x, y, gameId, userId);
        if (!result.trim().equals("1")) {
            // someone was faster or the square is already gone
            JOptionPane.showMessageDialog(this, "That square is not free any more.");
            startPolling();
            return;
        }

        myTurn = false;
        placeSymbol(x, y);
        moveCount++;

        int win = Integer.parseInt(proxy.checkWin(gameId).trim());
        if (win != 0) {
            gameOver = true;
            proxy.setGameState(gameId, win); // save the result in the database
            showResult(win);
            return;
        }

        statusLabel.setText("Waiting for the other player...");
        startPolling();
    }

    // Redraws the whole board from the server and works out whose turn it is
    private void updateFromServer(String board) {
        moveCount = 0;
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                owner[y][x] = 0;
                buttons[y][x].setSymbol("", TEXT);
                buttons[y][x].setClickable(false);
                buttons[y][x].setHighlighted(false, null);
            }
        }
        drawBoard(board);

        // X moves first, so an even number of moves means it is X's turn
        myTurn = (moveCount % 2 == 0) == (playerNum == 1);

        if (myTurn) {
            statusLabel.setText("Your turn - you are " + symbol());
            enableEmptySquares();
        } else {
            statusLabel.setText("Waiting for the other player...");
        }
    }

    // Board rows look like "pId,x,y" - one row for every move already made
    private void drawBoard(String board) {
        String[] rows = board.split("\n");
        for (String row : rows) {
            row = row.trim();
            if (row.isEmpty()) {
                continue;
            }
            String[] parts = row.split(",");
            if (parts.length < 3) {
                continue;
            }
            int pid = Integer.parseInt(parts[0].trim());
            int x = Integer.parseInt(parts[1].trim());
            int y = Integer.parseInt(parts[2].trim());

            owner[y][x] = pid;
            buttons[y][x].setSymbol(pid == userId ? symbol() : otherSymbol(),
                    pid == userId ? myColour() : otherColour());
            moveCount++;
        }
    }

    // Puts our own symbol on a square
    private void placeSymbol(int x, int y) {
        owner[y][x] = userId;
        buttons[y][x].setSymbol(symbol(), myColour());
    }

    // Only empty squares can be clicked
    private void enableEmptySquares() {
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                buttons[y][x].setClickable(buttons[y][x].getText().isEmpty());
            }
        }
    }

    // Locks the board and shows who won
    private void showResult(int state) {
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                buttons[y][x].setClickable(false);
            }
        }

        clearHighlights();
        if (state == 1 || state == 2) {
            highlightWinningLine(state);
        }

        String msg;
        if (state == 3) {
            msg = "It's a draw.";
        } else if (state == playerNum) {
            msg = "You win!";
        } else {
            msg = "You lost.";
        }

        statusLabel.setText(msg);
        JOptionPane.showMessageDialog(this, msg);
    }

    // Clears any stale winner markers before redrawing or showing a new result.
    private void clearHighlights() {
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                buttons[y][x].setHighlighted(false, null);
            }
        }
    }

    // Finds the three winning cells and marks them.
    private void highlightWinningLine(int state) {
        int winnerOwnerId = (state == playerNum) ? userId : findOpponentOwnerId();
        if (winnerOwnerId == 0) {
            return;
        }

        int[][] line = findWinningCells(winnerOwnerId);
        if (line == null) {
            return;
        }

        Color winColor = (state == 1) ? X_COLOR : O_COLOR;
        for (int i = 0; i < 3; i++) {
            int y = line[i][0];
            int x = line[i][1];
            buttons[y][x].setHighlighted(true, winColor);
        }
    }

    // Opponent id is any non-zero owner that is not us.
    private int findOpponentOwnerId() {
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                if (owner[y][x] != 0 && owner[y][x] != userId) {
                    return owner[y][x];
                }
            }
        }
        return 0;
    }

    // Checks 3 rows, 3 columns and 2 diagonals.
    private int[][] findWinningCells(int winnerOwnerId) {
        for (int y = 0; y < 3; y++) {
            if (owner[y][0] == winnerOwnerId && owner[y][1] == winnerOwnerId && owner[y][2] == winnerOwnerId) {
                return new int[][]{{y, 0}, {y, 1}, {y, 2}};
            }
        }

        for (int x = 0; x < 3; x++) {
            if (owner[0][x] == winnerOwnerId && owner[1][x] == winnerOwnerId && owner[2][x] == winnerOwnerId) {
                return new int[][]{{0, x}, {1, x}, {2, x}};
            }
        }

        if (owner[0][0] == winnerOwnerId && owner[1][1] == winnerOwnerId && owner[2][2] == winnerOwnerId) {
            return new int[][]{{0, 0}, {1, 1}, {2, 2}};
        }

        if (owner[0][2] == winnerOwnerId && owner[1][1] == winnerOwnerId && owner[2][0] == winnerOwnerId) {
            return new int[][]{{0, 2}, {1, 1}, {2, 0}};
        }

        return null;
    }

    // 1, 2 or 3 means the game has finished
    private boolean isGameOver(int state) {
        return state == 1 || state == 2 || state == 3;
    }

    // Starts the thread that waits for the opponent's move
    private void startPolling() {
        if (pollThread != null && pollThread.isAlive()) {
            return;
        }
        pollThread = new Thread(this);
        pollThread.start();
    }

    // Counts how many moves are on the server board
    private int countMoves(String board) {
        int n = 0;
        for (String row : board.split("\n")) {
            if (!row.trim().isEmpty()) {
                n++;
            }
        }
        return n;
    }

    // Our symbol and the opponent's symbol
    private String symbol() {
        return (playerNum == 1) ? "X" : "O";
    }

    private String otherSymbol() {
        return (playerNum == 1) ? "O" : "X";
    }

    // Our colour and the opponent's colour
    private Color myColour() {
        return (playerNum == 1) ? X_COLOR : O_COLOR;
    }

    private Color otherColour() {
        return (playerNum == 1) ? O_COLOR : X_COLOR;
    }

    // ------------------------------------------------------------------ //

    // The polling thread - checks the server every 2 seconds
    @Override
    public void run() {
        while (!gameOver) {
            try {
                Thread.sleep(2000); // wait 2 seconds between checks
            } catch (InterruptedException e) {
                return; // window closed
            }

            String state = proxy.getGameState(gameId).trim();
            if (state.startsWith("ERROR")) {
                return;
            }

            // the other player may have finished the game
            int st = Integer.parseInt(state);
            if (isGameOver(st)) {
                gameOver = true;
                SwingUtilities.invokeLater(() -> showResult(st));
                return;
            }

            String board = proxy.getBoard(gameId);
            if (board.startsWith("ERROR")) {
                continue; // still no moves
            }

            // nothing new on the board yet
            if (countMoves(board) <= moveCount) {
                continue;
            }

            SwingUtilities.invokeLater(() -> updateFromServer(board));

            // if the new move was the opponent's, it is our turn now
            if ((countMoves(board) % 2 == 0) == (playerNum == 1)) {
                return;
            }
        }
    }
}
