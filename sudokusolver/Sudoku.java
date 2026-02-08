/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sudokusolver;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

class Sudoku {
    int BoardWidth = 600;
    int BoardHeight = 650;
    
    String[] puzzle = {
        "--74916-5",
        "2---6-3-9",
        "-----7-1-",
        "-586----4",
        "--3----9-",
        "--62--187",
        "9-4-7---2",
        "67-83----",
        "81--45---"
    };

    String[] solution = {
        "387491625",
        "241568379",
        "569327418",
        "758619234",
        "123784596",
        "496253187",
        "934176852",
        "675832941",
        "812945763"
    };
    
    JFrame frame = new JFrame("Sudoku");
    JLabel textLabel = new JLabel();
    JPanel textPanel = new JPanel();
    JPanel boardPanel = new JPanel();
    JPanel buttonPanel = new JPanel();
    
    JTextField[][] tiles = new JTextField[9][9];
    int errorsCount = 0;
    
    // Colors for frame
    Color lightBlue = new Color(230, 240, 255);
    Color lightGray = new Color(245, 245, 245);
    Color errorColor = new Color(255, 200, 200);
    Color correctColor = new Color(200, 255, 200);
    Color fixedColor = new Color(220, 220, 220);
    
    Sudoku() {
        frame.setSize(BoardWidth, BoardHeight);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());
        
        // Text labels
        textLabel.setFont(new Font("Arial", Font.BOLD, 24));
        textLabel.setHorizontalAlignment(JLabel.CENTER);
        textLabel.setText("Sudoku - Errors: 0");
        textLabel.setOpaque(true);
        textLabel.setBackground(new Color(50, 50, 80));
        textLabel.setForeground(Color.WHITE);
        textLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        textPanel.setLayout(new BorderLayout());
        textPanel.add(textLabel, BorderLayout.CENTER);
        frame.add(textPanel, BorderLayout.NORTH);
        
        // Board panel
        boardPanel.setLayout(new GridLayout(9, 9, 0, 0));
        boardPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
        setupBoard();
        frame.add(boardPanel, BorderLayout.CENTER);
        
        // Button panel
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(50, 50, 80));
        
        JButton checkButton = new JButton("Check Solution");
        checkButton.setFont(new Font("Arial", Font.BOLD, 14));
        checkButton.addActionListener(e -> checkSolution());
        
        JButton resetButton = new JButton("Reset");
        resetButton.setFont(new Font("Arial", Font.BOLD, 14));
        resetButton.addActionListener(e -> resetBoard());
        
        JButton solveButton = new JButton("Show Solution");
        solveButton.setFont(new Font("Arial", Font.BOLD, 14));
        solveButton.addActionListener(e -> showSolution());
        
        buttonPanel.add(checkButton);
        buttonPanel.add(resetButton);
        buttonPanel.add(solveButton);
        frame.add(buttonPanel, BorderLayout.SOUTH);
        
        frame.setVisible(true);
    }
    
    void setupBoard() {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                JTextField tile = new JTextField();
                tiles[row][col] = tile;
                
                tile.setFont(new Font("Arial", Font.BOLD, 28));
                tile.setHorizontalAlignment(JTextField.CENTER);
                
                // Background color
                int boxRow = row / 3;
                int boxCol = col / 3;
                if ((boxRow + boxCol) % 2 == 0) {
                    tile.setBackground(lightBlue);
                } else {
                    tile.setBackground(lightGray);
                }
                
                // Borders for 3x3 box 
                int top = (row % 3 == 0) ? 2 : 1;
                int left = (col % 3 == 0) ? 2 : 1;
                int bottom = (row == 8) ? 2 : 0;
                int right = (col == 8) ? 2 : 0;
                tile.setBorder(BorderFactory.createMatteBorder(top, left, bottom, right, Color.BLACK));
                
                char puzzleChar = puzzle[row].charAt(col);
                if (puzzleChar != '-') {
                    // Pre-filled cells
                    tile.setText(String.valueOf(puzzleChar));
                    tile.setEditable(false);
                    tile.setBackground(fixedColor);
                    tile.setForeground(new Color(50, 50, 50));
                } else {
                    // Empty cell for user input
                    tile.setForeground(new Color(0, 100, 200));
                    final int r = row;
                    final int c = col;
                    final Color originalBg = tile.getBackground();
                    
                    // Validate input
                    tile.addKeyListener(new KeyAdapter() {
                        @Override
                        public void keyTyped(KeyEvent e) {
                            char ch = e.getKeyChar();
                            // limit digits 1-9
                            if (ch < '1' || ch > '9') {
                                e.consume();
                                return;
                            }
                            // limit one character
                            if (!tile.getText().isEmpty()) {
                                tile.setText("");
                            }
                        }
                        
                        @Override
                        public void keyReleased(KeyEvent e) {
                            validateCell(r, c, originalBg);
                        }
                    });
                }
                
                boardPanel.add(tile);
            }
        }
    }
    
    void validateCell(int row, int col, Color originalBg) {
        JTextField tile = tiles[row][col];
        String text = tile.getText().trim();
        
        if (text.isEmpty()) {
            tile.setBackground(originalBg);
            return;
        }
        
        char expected = solution[row].charAt(col);
        if (text.length() == 1 && text.charAt(0) == expected) {
            tile.setBackground(correctColor);
        } else {
            tile.setBackground(errorColor);
            errorsCount++;
            textLabel.setText("Sudoku - Errors: " + errorsCount);
        }
        
        // Check puzzle completion
        if (isPuzzleComplete()) {
            textLabel.setText("🎉 Congratulations! You solved it!");
            textLabel.setBackground(new Color(0, 150, 0));
        }
    }
    
    boolean isPuzzleComplete() {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                String text = tiles[row][col].getText().trim();
                if (text.isEmpty() || text.charAt(0) != solution[row].charAt(col)) {
                    return false;
                }
            }
        }
        return true;
    }
    
    void checkSolution() {
        boolean allCorrect = true;
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (puzzle[row].charAt(col) == '-') {
                    String text = tiles[row][col].getText().trim();
                    char expected = solution[row].charAt(col);
                    
                    if (text.isEmpty()) {
                        allCorrect = false;
                    } else if (text.charAt(0) != expected) {
                        tiles[row][col].setBackground(errorColor);
                        allCorrect = false;
                    } else {
                        tiles[row][col].setBackground(correctColor);
                    }
                }
            }
        }
        
        if (allCorrect && isPuzzleComplete()) {
            textLabel.setText("Congratulations! You solved it!");
            textLabel.setBackground(new Color(0, 150, 0));
        } else if (!isPuzzleComplete()) {
            JOptionPane.showMessageDialog(frame, 
                "Some cells are empty or incorrect. Keep trying!", 
                "Not Complete", 
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    void resetBoard() {
        errorsCount = 0;
        textLabel.setText("Sudoku - Errors: 0");
        textLabel.setBackground(new Color(50, 50, 80));
        
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (puzzle[row].charAt(col) == '-') {
                    tiles[row][col].setText("");
                    
                    // Reset background color
                    int boxRow = row / 3;
                    int boxCol = col / 3;
                    if ((boxRow + boxCol) % 2 == 0) {
                        tiles[row][col].setBackground(lightBlue);
                    } else {
                        tiles[row][col].setBackground(lightGray);
                    }
                }
            }
        }
    }
    
    void showSolution() {
        int result = JOptionPane.showConfirmDialog(frame, 
            "Are you sure you want to see the solution?", 
            "Show Solution", 
            JOptionPane.YES_NO_OPTION);
        
        if (result == JOptionPane.YES_OPTION) {
            for (int row = 0; row < 9; row++) {
                for (int col = 0; col < 9; col++) {
                    if (puzzle[row].charAt(col) == '-') {
                        tiles[row][col].setText(String.valueOf(solution[row].charAt(col)));
                        tiles[row][col].setBackground(correctColor);
                        tiles[row][col].setEditable(false);
                    }
                }
            }
            textLabel.setText("Solution Revealed");
            textLabel.setBackground(new Color(100, 100, 150));
        }
    }
}