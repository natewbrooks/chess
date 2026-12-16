package chess;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.JLabel;

import chess.components.ChessBox;
import chess.pieces.Bishop;
import chess.pieces.Empty;
import chess.pieces.King;
import chess.pieces.Knight;
import chess.pieces.Pawn;
import chess.pieces.Piece;
import chess.pieces.Piece.Team;
import chess.pieces.Queen;
import chess.pieces.Rook;

public class Board {
    public Map<String, ChessBox> grid = new LinkedHashMap<String, ChessBox>();
    public int current_round = 1;
    public Team activeTeam = Team.WHITE;
    public Coordinates enPassantTarget; // square a pawn just jumped over, null if there isn't one
    public final int ROW_SIZE = 8;
    public final int COL_SIZE = 8;

    public void assemble() {
        for (int i = ROW_SIZE; i >= 1; i--) {
            for (char col = 'A'; col <= 'H'; col++) {
                ChessBox box = new ChessBox(i, (int) (col - 'A' + 1));
                grid.put(Character.toString(col) + i, box);
            }
        }
        setupChess();
        // System.out.println(b.keySet());
        // b.get("B2").chessPiece = new Pawn(b.get("B2").chessPiece.coords);
        // b.get("B2").add(new JLabel("PAWN!"));
        return;
    }

    public void setupChess() {
        for (char col = 'A'; col <= 'H'; col++) {
            String s = Character.toString(col);
            switch (col) {
                case 'A':
                case 'H':
                    // Rooks at corners.
                    Rook whiteRook = new Rook(grid.get(s + 1).chessPiece.coords, Team.WHITE);
                    grid.get(s + 1).chessPiece = whiteRook;
                    grid.get(s + 1).updateIcon(whiteRook);

                    Rook blackRook = new Rook(grid.get(s + 8).chessPiece.coords, Team.BLACK);
                    grid.get(s + 8).chessPiece = blackRook;
                    grid.get(s + 8).updateIcon(blackRook);
                    break;
                case 'B':
                case 'G':
                    // Knights.
                    Knight whiteKnight = new Knight(grid.get(s + 1).chessPiece.coords, Team.WHITE);
                    grid.get(s + 1).chessPiece = whiteKnight;
                    grid.get(s + 1).updateIcon(whiteKnight);

                    Knight blackKnight = new Knight(grid.get(s + 8).chessPiece.coords, Team.BLACK);
                    grid.get(s + 8).chessPiece = blackKnight;
                    grid.get(s + 8).updateIcon(blackKnight);
                    break;
                case 'C':
                case 'F':
                    // Bishops.
                    Bishop whiteBishop = new Bishop(grid.get(s + 1).chessPiece.coords, Team.WHITE);
                    grid.get(s + 1).chessPiece = whiteBishop;
                    grid.get(s + 1).updateIcon(whiteBishop);

                    Bishop blackBishop = new Bishop(grid.get(s + 8).chessPiece.coords, Team.BLACK);
                    grid.get(s + 8).chessPiece = blackBishop;
                    grid.get(s + 8).updateIcon(blackBishop);
                    break;
                case 'D':
                    // Queen.
                    Queen whiteQueen = new Queen(grid.get(s + 1).chessPiece.coords, Team.WHITE);
                    grid.get(s + 1).chessPiece = whiteQueen;
                    grid.get(s + 1).updateIcon(whiteQueen);

                    Queen blackQueen = new Queen(grid.get(s + 8).chessPiece.coords, Team.BLACK);
                    grid.get(s + 8).chessPiece = blackQueen;
                    grid.get(s + 8).updateIcon(blackQueen);
                    break;
                case 'E':
                    // King.
                    King whiteKing = new King(grid.get(s + 1).chessPiece.coords, Team.WHITE);
                    grid.get(s + 1).chessPiece = whiteKing;
                    grid.get(s + 1).updateIcon(whiteKing);

                    King blackKing = new King(grid.get(s + 8).chessPiece.coords, Team.BLACK);
                    grid.get(s + 8).chessPiece = blackKing;
                    grid.get(s + 8).updateIcon(blackKing);
                    break;
            }

            // Pawns.
            Pawn whitePawn = new Pawn(grid.get(s + 2).chessPiece.coords, Team.WHITE);
            grid.get(s + 2).chessPiece = whitePawn;
            grid.get(s + 2).updateIcon(whitePawn);

            Pawn blackPawn = new Pawn(grid.get(s + 7).chessPiece.coords, Team.BLACK);
            grid.get(s + 7).chessPiece = blackPawn;
            grid.get(s + 7).updateIcon(blackPawn);
        }
    }

    // public void setupChess() {
    // for (char col = 'A'; col <= 'H'; col++) {
    // String s = Character.toString(col);
    // Pawn white = new Pawn(grid.get(s + 2).chessPiece.coords, Team.WHITE);
    // grid.get(s + 2).chessPiece = white;
    // // add to ui
    // grid.get(s + 2).updateIcon(white);

    // Pawn black = new Pawn(grid.get(s + 7).chessPiece.coords, Team.BLACK);
    // grid.get(s + 7).chessPiece = black;
    // grid.get(s + 7).chessPiece.team = Team.BLACK;
    // // add to ui
    // grid.get(s + 7).updateIcon(black);

    // }
    // }

    public void move(ChessBox currentBox, ChessBox newBox) {
        Piece piece = currentBox.chessPiece;
        Coordinates from = new Coordinates(piece.coords);
        Coordinates to = new Coordinates(newBox.chessPiece.coords);

        if (piece.team != activeTeam || !legalMoves(piece).contains(to)) {
            // Do not allow a piece to be moved if it's not its team's turn or the move is illegal
            return;
        }

        boolean enPassant = piece instanceof Pawn && to.equals(enPassantTarget);
        newBox.swapChessPieces(currentBox);

        if (enPassant) {
            // remove the pawn that got passed
            place(new Empty(new Coordinates(from.row, to.col), Team.NONE));
        } else if (piece instanceof King && Math.abs(to.col - from.col) == 2) {
            // castling, bring the rook to the other side of the king
            int rookCol = (to.col > from.col) ? 8 : 1;
            ChessBox rookBox = search(new Coordinates(from.row, rookCol).position);
            ChessBox rookTarget = search(new Coordinates(from.row, (from.col + to.col) / 2).position);
            rookTarget.swapChessPieces(rookBox);
        } else if (piece instanceof Pawn && (to.row == 1 || to.row == 8)) {
            // promotion is always a queen
            place(new Queen(to, piece.team));
        }

        // Update en passant availability
        enPassantTarget = null;
        if (piece instanceof Pawn && Math.abs(to.row - from.row) == 2) {
            enPassantTarget = new Coordinates((from.row + to.row) / 2, from.col);
        }

        // switch active team
        switch (activeTeam) {
            case WHITE:
                activeTeam = Team.BLACK;
                break;
            case BLACK:
                activeTeam = Team.WHITE;
                break;
            case NONE:
                break;
        }
    }

    public void place(Piece piece) {
        ChessBox box = search(piece.coords.position);
        box.chessPiece = piece;
        box.updateIcon(piece);
    }

    public ArrayList<Coordinates> legalMoves(Piece piece) {
        ArrayList<Coordinates> endpoints = new ArrayList<>();
        for (Coordinates target : piece.move()) {
            if (!leavesKingInCheck(piece, target)) {
                endpoints.add(target);
            }
        }
        for (Coordinates target : piece.attack()) {
            // most pieces attack the same way they move so skip the repeats
            if (!endpoints.contains(target) && !leavesKingInCheck(piece, target)) {
                endpoints.add(target);
            }
        }
        return endpoints;
    }

    public boolean inCheck(Team team) {
        for (ChessBox box : grid.values()) {
            Piece piece = box.chessPiece;
            if (piece instanceof Empty || piece.team == team) {
                continue;
            }
            for (Coordinates target : piece.attack()) {
                Piece hit = search(target.position).chessPiece;
                if (hit instanceof King && hit.team == team) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean leavesKingInCheck(Piece piece, Coordinates target) {
        Coordinates from = piece.coords;
        ChessBox currentBox = search(from.position);
        ChessBox newBox = search(target.position);
        ChessBox capturedBox = newBox;
        if (piece instanceof Pawn && target.equals(enPassantTarget)) {
            // the captured pawn is beside this one, not on the target
            capturedBox = search(new Coordinates(from.row, target.col).position);
        }
        Piece captured = capturedBox.chessPiece;
        Piece replaced = newBox.chessPiece;

        // pretend to make the move
        capturedBox.chessPiece = new Empty(captured.coords, Team.NONE);
        currentBox.chessPiece = new Empty(from, Team.NONE);
        newBox.chessPiece = piece;
        piece.coords = target;

        boolean check = inCheck(piece.team);

        // put everything back
        piece.coords = from;
        newBox.chessPiece = replaced;
        capturedBox.chessPiece = captured;
        currentBox.chessPiece = piece;
        return check;
    }

    public boolean hasLegalMove(Team team) {
        for (ChessBox box : grid.values()) {
            Piece piece = box.chessPiece;
            if (piece.team == team && !(piece instanceof Empty) && legalMoves(piece).size() > 0) {
                return true;
            }
        }
        return false;
    }

    public String status() {
        String name = (activeTeam == Team.WHITE) ? "White" : "Black";
        String opponent = (activeTeam == Team.WHITE) ? "Black" : "White";
        boolean check = inCheck(activeTeam);

        if (!hasLegalMove(activeTeam)) {
            if (check) {
                return "Checkmate - " + opponent + " wins!";
            }
            return "Stalemate - draw";
        }

        if (check) {
            return name + " to move - check!";
        }
        return name + " to move";
    }

    public void reset() {
        // clear the board then set it back up
        for (ChessBox box : grid.values()) {
            place(new Empty(box.chessPiece.coords, Team.NONE));
        }
        setupChess();
        activeTeam = Team.WHITE;
        enPassantTarget = null;
    }

    public ChessBox search(String position) {
        return grid.get(position);
    }
}