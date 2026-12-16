package chess.pieces;

import java.awt.Image;
import java.util.ArrayList;

import javax.swing.ImageIcon;
import javax.swing.JLabel;

import chess.Client;
import chess.Coordinates;
import chess.components.ChessBox;

public class King extends Piece {

    public King(Coordinates c, Team team) {
        super(c, team);
        whiteIcon = new ImageIcon(
                new ImageIcon(King.class.getResource("/chess/icons/WhiteKing60.png")).getImage().getScaledInstance(75, 75,
                        Image.SCALE_SMOOTH));
        blackIcon = new ImageIcon(
                new ImageIcon(King.class.getResource("/chess/icons/BlackKing60.png")).getImage().getScaledInstance(75, 75,
                        Image.SCALE_SMOOTH));
        switch (team) {
            case WHITE:
                this.setIcon(whiteIcon);
                break;
            case BLACK:
                this.setIcon(blackIcon);
                break;
            case NONE:
                this.setIcon(null);
                break;
        }
        this.setHorizontalAlignment(JLabel.CENTER);
    }

    public King(char row, int col) {
        super(row, col);
        whiteIcon = new ImageIcon(King.class.getResource("/chess/icons/WhiteKing60.png"));
        blackIcon = new ImageIcon(King.class.getResource("/chess/icons/BlackKing60.png"));
    }

    public ArrayList<Coordinates> move() {
        ArrayList<Coordinates> endpoints = attack();
        if (!first_move || Client.board.inCheck(team)) {
            return endpoints;
        }

        // Castling
        int[][] sides = { { 1, -1 }, { 8, 1 } }; // rook column, direction
        for (int[] side : sides) {
            Piece rook = Client.board.search(new Coordinates(coords.row, side[0]).position).chessPiece;
            if (!(rook instanceof Rook) || rook.team != this.team || !rook.first_move) {
                continue;
            }

            boolean blocked = false;
            for (int col = coords.col + side[1]; col != side[0]; col += side[1]) {
                if (!isEmpty(new Coordinates(coords.row, col))) {
                    blocked = true;
                }
            }

            // the king can't pass through an attacked square
            Coordinates passed = new Coordinates(coords.row, coords.col + side[1]);
            if (!blocked && !Client.board.leavesKingInCheck(this, passed)) {
                endpoints.add(new Coordinates(coords.row, coords.col + 2 * side[1]));
            }
        }
        return endpoints;
    }

    // In Chess, the King's attack is the same as its move, just without castling
    public ArrayList<Coordinates> attack() {
        ArrayList<Coordinates> endpoints = new ArrayList<>();
        int[][] offsets = { { -1, -1 }, { -1, 0 }, { -1, 1 }, { 0, -1 }, { 0, 1 }, { 1, -1 }, { 1, 0 }, { 1, 1 } };
        for (int[] offset : offsets) {
            Coordinates target = new Coordinates(coords.row + offset[0], coords.col + offset[1]);
            ChessBox box = Client.board.search(target.position);
            if (box != null) {
                Piece piece = box.chessPiece;
                if (piece instanceof Empty || piece.team != this.team) {
                    endpoints.add(target);
                }
            }
        }
        return endpoints;
    }
}
