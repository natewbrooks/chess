package chess;

import java.util.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import org.w3c.dom.events.MouseEvent;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.Stack;

import chess.components.ChessBox;
import chess.components.MovementMarker;
import chess.pieces.Empty;
import chess.pieces.Pawn;
import chess.pieces.Piece;
import chess.pieces.Piece.Team;

public class Client {
    public static ChessBox currentBox;
    public static JPanel contentPanel;
    public static final boolean SHOW_ALL_COORDS = false;
    public static final Color SELECTION_COLOR = new Color(255, 153, 204);
    public static Board board = new Board();
    public static final Color PANEL_COLOR = new Color(38, 36, 33);
    public static JPanel turnPanel = new JPanel(new GridLayout(2, 1));
    public static JLabel statusLabel = new JLabel();
    public static JLabel detailLabel = new JLabel();
    public static DefaultTableModel moves = new DefaultTableModel(0, 3);
    public static JTable movesTable = new JTable(moves);
    public static JButton undoButton = new JButton("Undo");
    public static JButton drawButton = new JButton("Draw");
    public static JButton resignButton = new JButton("Resign");
    public static JButton newGameButton = new JButton("New Game");
    // super unnecessary to hold it in a stack
    public static Stack<ChessBox> movementOptionsStack = new Stack<ChessBox>();
    public static Stack<ChessBox> attackOptionsStack = new Stack<ChessBox>();

    public static void main(String[] args) {
        JFrame frame = new JFrame("Chess");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // the web page turns this on to hide the title bar
        frame.setUndecorated(Boolean.getBoolean("chess.web"));
        frame.setSize(980, 724);
        frame.setLayout(new BorderLayout(0, 0));
        if (!frame.isUndecorated()) {
            frame.setLocationRelativeTo(null);
        }
        frame.getContentPane().setBackground(Color.BLACK);
        frame.setResizable(false);

        contentPanel = new JPanel(new BorderLayout(0, 0));
        contentPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 10, false));
        frame.add(contentPanel, BorderLayout.CENTER);

        JPanel chessboardPanel = new JPanel(new GridLayout(8, 8, 0, 0));
        chessboardPanel.setBackground(Color.BLACK);
        contentPanel.add(chessboardPanel, BorderLayout.CENTER);

        // make the board
        board.assemble();
        for (ChessBox box : board.grid.values()) {
            chessboardPanel.add(box);
        }

        contentPanel.add(createSidePanel(), BorderLayout.EAST);
        updateSidePanel();

        frame.setVisible(true);
    }

    public static JPanel createSidePanel() {
        JPanel sidePanel = new JPanel(new BorderLayout(0, 10));
        sidePanel.setBackground(PANEL_COLOR);
        sidePanel.setBorder(new EmptyBorder(0, 10, 0, 0));
        sidePanel.setPreferredSize(new Dimension(260, 0));

        // whose turn it is and how the game ended
        turnPanel.setBorder(new EmptyBorder(12, 12, 12, 12));
        statusLabel.setFont(new Font("SANS_SERIF", Font.BOLD, 24));
        detailLabel.setFont(new Font("SANS_SERIF", Font.BOLD, 16));
        turnPanel.add(statusLabel);
        turnPanel.add(detailLabel);
        sidePanel.add(turnPanel, BorderLayout.NORTH);

        // every move so far, one row for each pair
        movesTable.setTableHeader(null);
        movesTable.setEnabled(false);
        movesTable.setShowGrid(false);
        movesTable.setRowHeight(28);
        movesTable.setFont(new Font("SANS_SERIF", Font.BOLD, 16));
        movesTable.setBackground(PANEL_COLOR);
        movesTable.setForeground(Color.WHITE);
        movesTable.getColumnModel().getColumn(0).setMaxWidth(44);
        JScrollPane scrollPane = new JScrollPane(movesTable);
        scrollPane.setBorder(new EmptyBorder(0, 12, 0, 0));
        scrollPane.setBackground(PANEL_COLOR);
        scrollPane.getViewport().setBackground(PANEL_COLOR);
        sidePanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        buttonPanel.setBackground(PANEL_COLOR);
        buttonPanel.setBorder(new EmptyBorder(0, 10, 10, 10));
        ActionListener listener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearSelection();
                if (e.getSource() == undoButton) {
                    board.undo();
                } else if (e.getSource() == drawButton) {
                    board.result = "Draw - by agreement";
                } else if (e.getSource() == resignButton) {
                    board.resign();
                } else {
                    board.reset();
                }
                updateSidePanel();
            }
        };
        for (JButton button : new JButton[] { undoButton, drawButton, resignButton, newGameButton }) {
            button.setFont(new Font("SANS_SERIF", Font.BOLD, 14));
            button.setBackground(new Color(69, 66, 62));
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            button.setBorder(new EmptyBorder(12, 0, 12, 0));
            button.addActionListener(listener);
            buttonPanel.add(button);
        }
        sidePanel.add(buttonPanel, BorderLayout.SOUTH);
        return sidePanel;
    }

    public static void updateSidePanel() {
        String[] status = board.status().split(" - ");
        statusLabel.setText(status[0]);
        detailLabel.setText(status.length > 1 ? status[1] : "Move " + (board.notation.size() / 2 + 1));

        // the panel takes the color of the team to move
        boolean white = board.activeTeam == Team.WHITE;
        turnPanel.setBackground(white ? Color.WHITE : Color.BLACK);
        statusLabel.setForeground(white ? Color.BLACK : Color.WHITE);
        detailLabel.setForeground(white ? Color.DARK_GRAY : Color.LIGHT_GRAY);

        moves.setRowCount(0);
        for (int i = 0; i < board.notation.size(); i += 2) {
            String black = i + 1 < board.notation.size() ? board.notation.get(i + 1) : "";
            moves.addRow(new Object[] { (i / 2 + 1) + ".", board.notation.get(i), black });
        }
        movesTable.scrollRectToVisible(movesTable.getCellRect(moves.getRowCount() - 1, 0, true));

        undoButton.setEnabled(board.result != null || !board.history.isEmpty());
        drawButton.setEnabled(!board.isOver());
        resignButton.setEnabled(!board.isOver());
    }

    public static void clearSelection() {
        refreshMovementOptions();
        if (currentBox != null) {
            deselectBox(currentBox);
            currentBox = null;
        }
    }

    public static void highlightSelectedPiece(ChessBox newBox) {
        System.out.println("BOX CLICKED: " + newBox.chessPiece.coordinates());
        if (currentBox == newBox || board.result != null) {
            return;
        }

        if (currentBox != null && newBox.chessPiece.team == currentBox.chessPiece.team) {
            // If a piece from the same team is selected, deselect the current piece
            refreshMovementOptions();
            deselectBox(currentBox);
            currentBox = newBox;
            selectBox(newBox);
            displayMovementOptions();
            return;
        }

        if (currentBox != null && !movementOptionsStack.contains(newBox) && !attackOptionsStack.contains(newBox)) {
            // If an empty tile that's not a valid move is clicked, deselect the current
            // piece
            refreshMovementOptions();
            deselectBox(currentBox);
            currentBox = null;
            return;
        }

        if (currentBox == null) {
            if (newBox.chessPiece instanceof Empty) {
                return;
            } else {
                if (newBox.chessPiece.team != board.activeTeam) {
                    return;
                } else {
                    refreshMovementOptions();
                    selectBox(newBox);
                    currentBox = newBox;
                    displayMovementOptions();
                    return;
                }
            }
        } else {
            if (board.legalMoves(currentBox.chessPiece).contains(newBox.chessPiece.coords)) {
                board.move(currentBox, newBox);
                updateSidePanel();
                deselectBox(currentBox);
                currentBox = null;
                refreshMovementOptions();
            }
        }
    }

    public static void selectBox(ChessBox box) {
        box.setBorder(BorderFactory.createLineBorder(SELECTION_COLOR, 5, false));
        box.revalidate();
        box.repaint();
        box.active = true;
    }

    public static void deselectBox(ChessBox box) {
        box.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        box.revalidate();
        box.repaint();
        box.active = false;
    }

    public static void displayMovementOptions() {
        if (currentBox.chessPiece instanceof Empty) {
            return;
        }

        // Refresh previous markers before setting new ones
        refreshMovementOptions();

        movementOptionsStack = new Stack<ChessBox>();
        attackOptionsStack = new Stack<ChessBox>();

        for (Coordinates coordinate : board.legalMoves(currentBox.chessPiece)) {
            ChessBox box = board.search(coordinate.position);
            boolean attack = !(box.chessPiece instanceof Empty);
            if (currentBox.chessPiece instanceof Pawn && coordinate.equals(board.enPassantTarget)) {
                attack = true;
            }

            if (attack) {
                attackOptionsStack.add(box);
            } else {
                movementOptionsStack.add(box);
            }
            box.add(new MovementMarker(attack));
            box.revalidate();
            box.repaint();
        }
    }

    public static void refreshMovementOptions() {
        if (movementOptionsStack.size() > 0) {
            for (ChessBox box : movementOptionsStack) {
                for (Component c : box.getComponents()) {
                    if (c instanceof MovementMarker) {
                        box.remove(c);
                        box.revalidate();
                        box.repaint();
                    }
                }
            }
        }

        if (attackOptionsStack.size() > 0) {
            for (ChessBox box : attackOptionsStack) {
                for (Component c : box.getComponents()) {
                    if (c instanceof MovementMarker) {
                        box.remove(c);
                        box.revalidate();
                        box.repaint();
                    }
                }
            }
        }
        movementOptionsStack.clear();
        attackOptionsStack.clear();
    }
}
