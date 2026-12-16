package chess;

import java.util.ArrayList;
import java.util.List;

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

// Counts every legal move sequence and compares it to the known totals (perft).
// run from the folder above with: java chess.RulesTest
public class RulesTest {
    static final Board board = Client.board;

    public static void main(String[] args) {
        board.assemble();
        String start = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR";
        expect(400, perft(start, new ArrayList<>(), 2), "start, depth 2");
        String kiwipete = "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R";
        expect(2039, perft(kiwipete, new ArrayList<>(), 2), "castling, pins and en passant, depth 2");

        load("7k/P7/8/8/8/8/8/K7");
        play("A7", "A8");
        expect("Black to move - check!", board.status(), "promotion gives check");
        if (!(board.search("A8").chessPiece instanceof Queen)) {
            throw new AssertionError("pawn did not become a queen");
        }
        load(start);
        for (String move : "F2F3 E7E5 G2G4 D8H4".split(" ")) {
            play(move.substring(0, 2), move.substring(2));
        }
        expect("Checkmate - Black wins!", board.status(), "fool's mate");
        load("k7/8/1Q6/8/8/8/8/K7");
        board.activeTeam = Team.BLACK;
        expect("Stalemate - draw", board.status(), "stalemate");
        board.reset();
        expect("White to move", board.status(), "new game");

        // en passant, castling both ways, captures and a promotion
        load(start);
        for (String move : "E2E4 A7A6 E4E5 D7D5 E5D6 C7D6 G1F3 B8C6 F1C4 C8G4 E1G1 D8A5 H2H3 E8C8".split(" ")) {
            play(move.substring(0, 2), move.substring(2));
        }
        expect("[e4, a6, e5, d5, exd6, cxd6, Nf3, Nc6, Bc4, Bg4, O-O, Qa5, h3, O-O-O]", board.notation, "move list");
        board.undo();
        expect("King Black E8", board.search("E8").chessPiece.getClass().getSimpleName() + " Black E8", "undo castling");
        expect(13, board.notation.size(), "undo drops the last move");
        board.resign();
        expect("Black resigned - White wins!", board.status(), "resign");
        play("H7", "H6");
        expect(13, board.notation.size(), "no moves after resigning");
        board.undo();
        expect("Black to move", board.status(), "undo takes back a resignation");
        load("k7/8/8/8/8/R7/8/R3K3");
        expect("R1a2", board.write(board.search("A1").chessPiece, new Coordinates(1, 1), new Coordinates(2, 1)), "same column");
        load("k7/8/8/8/8/8/8/1N1K1N2");
        expect("Nbd2", board.write(board.search("B1").chessPiece, new Coordinates(1, 2), new Coordinates(2, 4)), "same row");
        load("7k/P7/8/8/8/8/8/K7");
        play("A7", "A8");
        expect("[a8=Q+]", board.notation, "promotion with check");
    }

    static void expect(Object want, Object got, String name) {
        if (!String.valueOf(want).equals(String.valueOf(got))) {
            throw new AssertionError(name + ": expected " + want + ", got " + got);
        }
        System.out.println("ok " + name);
    }

    static void play(String from, String to) {
        board.move(board.search(from), board.search(to));
    }

    static long perft(String placement, List<String> path, int depth) {
        load(placement);
        for (String move : path) {
            play(move.substring(0, 2), move.substring(2));
        }
        List<String> moves = new ArrayList<>();
        for (ChessBox box : board.grid.values()) {
            if (box.chessPiece.team == board.activeTeam) {
                for (Coordinates to : board.legalMoves(box.chessPiece)) {
                    moves.add(box.chessPiece.coords.position + to.position);
                }
            }
        }
        if (depth == 1) {
            return moves.size();
        }
        long total = 0;
        for (String move : moves) {
            path.add(move);
            total += perft(placement, path, depth - 1);
            path.remove(path.size() - 1);
        }
        return total;
    }

    // sets up the board from the first part of a FEN string, white to move
    static void load(String placement) {
        board.reset();
        int row = 8;
        int col = 1;
        for (char c : placement.toCharArray()) {
            if (c == '/') {
                row--;
                col = 1;
            } else if (Character.isDigit(c)) {
                for (int i = c - '0'; i > 0; i--) {
                    set(new Empty(row, col++));
                }
            } else {
                Coordinates at = new Coordinates(row, col++);
                Team team = Character.isUpperCase(c) ? Team.WHITE : Team.BLACK;
                Piece piece = create(Character.toLowerCase(c), at, team);
                piece.first_move = !(piece instanceof Pawn) || row == (team == Team.WHITE ? 2 : 7);
                set(piece);
            }
        }
    }

    static void set(Piece piece) {
        board.search(piece.coords.position).chessPiece = piece;
    }

    static Piece create(char type, Coordinates at, Team team) {
        switch (type) {
            case 'p':
                return new Pawn(at, team);
            case 'n':
                return new Knight(at, team);
            case 'b':
                return new Bishop(at, team);
            case 'r':
                return new Rook(at, team);
            case 'q':
                return new Queen(at, team);
            default:
                return new King(at, team);
        }
    }
}
