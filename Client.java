package chess;

import java.util.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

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
    public static JLabel statusLabel = new JLabel();
    // super unnecessary to hold it in a stack
    public static Stack<ChessBox> movementOptionsStack = new Stack<ChessBox>();
    public static Stack<ChessBox> attackOptionsStack = new Stack<ChessBox>();

    public static void main(String[] args) {
        JFrame frame = new JFrame("Chess");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // the web page turns this on to hide the title bar
        frame.setUndecorated(Boolean.getBoolean("chess.web"));
        frame.setSize(720, 780);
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

        JPanel infoPanel = new JPanel();
        infoPanel.setBackground(Color.ORANGE);
        contentPanel.add(infoPanel, BorderLayout.SOUTH);

        // make the board
        board.assemble();
        for (ChessBox box : board.grid.values()) {
            chessboardPanel.add(box);
        }

        // whose turn it is and how the game ended
        statusLabel.setText(board.status());
        statusLabel.setFont(new Font("SANS_SERIF", Font.BOLD, 24));
        infoPanel.add(statusLabel);

        JButton newGameButton = new JButton("New Game");
        newGameButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                newGame();
            }
        });
        infoPanel.add(newGameButton);

        frame.setVisible(true);
    }

    public static void newGame() {
        refreshMovementOptions();
        if (currentBox != null) {
            deselectBox(currentBox);
            currentBox = null;
        }
        board.reset();
        statusLabel.setText(board.status());
    }

    public static void highlightSelectedPiece(ChessBox newBox) {
        System.out.println("BOX CLICKED: " + newBox.chessPiece.coordinates());
        if (currentBox == newBox) {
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
                statusLabel.setText(board.status());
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
