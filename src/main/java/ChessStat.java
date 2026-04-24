import javax.swing.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

enum Side { white, black }

enum Piece {
    all("A"),
    pawn("P"),
    knight("N"),
    bishop("B"),
    rook("R"),
    queen("Q"),
    king("K");
    final String letter;
    Piece(String l) { letter = l; }

    static Piece getPiece(String letter) {
        return Arrays.stream(values())
                .filter(e -> e.letter.equals(letter))
                .findFirst().orElse(null);
    }
}

public class ChessStat {

    static String chessfile = "lichess_db_standard_rated_2013-01.pgn";
    Map<Integer,Map<Piece,Integer>> pieceMapByPly = new HashMap<>();
    Map<Integer,Map<Piece,Map<String,Integer>>> pieceCoordMapByPly = new HashMap<>();

    public static void main(String[] args) {
        ChessStat stat = new ChessStat();
        stat.calcPieces(); //stat.printBoard(Piece.queen,99);
        SwingUtilities.invokeLater(() -> HeatmapFrame.show(stat));
    }

    void printBoard(Piece piece, int ply) {
        Map<String,Integer> map = pieceCoordMapByPly.get(ply).get(piece);

        int total = map.values().stream().mapToInt(i -> i).sum();

        System.out.println("\n=== " + piece + " square distribution ===");

        for (int rank = 8; rank >= 1; rank--) {
            for (char file = 'a'; file <= 'h'; file++) {
                String sq = "" + file + rank;
                int count = map.getOrDefault(sq, 0);
                double pct = total == 0 ? 0 : (100.0 * count / total);

                System.out.printf("%5.1f", pct); // percentage per square
            }
            System.out.println();
        }

        System.out.println("     a    b    c    d    e    f    g    h");
    }

    void calcPieces() {

        try (
                FileReader fr = new FileReader(chessfile);
                BufferedReader br = new BufferedReader(fr)
        ) {
            String line = br.readLine();
            while (line != null) {
                if (line.startsWith("1.")) {
                    String[] tokens = line.split(" ");
                    int ply = 0;
                    for (String token : tokens) {
                        if (!token.contains(".")) parseMove(token, ply++);
                    }
                }
                line = br.readLine();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    void initPly(int ply) {
        pieceMapByPly.putIfAbsent(ply, new HashMap<>());
        pieceCoordMapByPly.putIfAbsent(ply, new HashMap<>());
        for (Piece piece : Piece.values()) {
            pieceMapByPly.get(ply).putIfAbsent(piece, 0);
            pieceCoordMapByPly.get(ply).putIfAbsent(piece, new HashMap<>());
        }
    }

    void parseMove(String token, int ply) {
        initPly(ply);
        Side side = ply % 2 == 0 ? Side.white : Side.black;
        String square;
        if (token.startsWith("O-O-O")) {
            square = side == Side.black ? "c8" : "c1";
            incPiece(Piece.king,ply);
            incPiece(Piece.all, ply);
            incPieceSquare(Piece.king,square,ply);
        } else if (token.startsWith("O-O")) {
            square = side == Side.black ? "g8" : "g1";
            incPiece(Piece.king,ply);
            incPiece(Piece.all, ply);
            incPieceSquare(Piece.king,square,ply);
        } else {
            String pChar = token.substring(0,1);
            Piece piece = isUppercase(pChar)
                    ? Piece.getPiece(pChar)
                    : Piece.pawn;
            if (piece == null) return;
            incPiece(piece,ply);
            incPiece(Piece.all,ply);
            int i = token.length() - 1;
            while (!isNumeric(token.charAt(i))) { i--; }
            if (i > 0) { //log(token + ", " + i);
                square = token.substring(i-1,i+1);
                incPieceSquare(piece, square,ply);
                incPieceSquare(Piece.all, square,ply);
            }
        }
    }

    void incPiece(Piece piece, int ply) {
        pieceMapByPly.get(ply).put(piece, pieceMapByPly.get(ply).get(piece) + 1);
    }

    void incPieceSquare(Piece piece, String square, int ply) {
        pieceCoordMapByPly.get(ply).get(piece).putIfAbsent(square, 0);
        int sqrCount = pieceCoordMapByPly.get(ply).get(piece).get(square);
        pieceCoordMapByPly.get(ply).get(piece).put(square,sqrCount + 1);
    }

    boolean isUppercase(String letter) {
        return letter.equals(letter.toUpperCase());
    }

    boolean isNumeric(char str) {
        return (str >= '0' && str <= '9');
    }

    void dumpStats(int ply) {
        int totalMoves = pieceMapByPly.get(ply).get(Piece.all);
        System.out.println("\n=== Piece Move Percentages ===");
        for (Piece p : Piece.values()) {
            if (p == Piece.all) continue;
            int count = pieceMapByPly.get(ply).get(p);
            double pct = 100.0 * count / totalMoves;
            System.out.printf("%-6s: %8d (%6.2f%%)\n", p.name(), count, pct);
        }

        for (Piece p : Piece.values()) {
            printBoard(p,ply);
        }
    }

    void log(String msg) {
        System.out.println(msg);
    }
}
