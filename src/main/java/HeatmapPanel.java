import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class HeatmapPanel extends JPanel {

    private final ChessStat stat;
    private Piece piece = Piece.knight;
    private int ply = 0;
    private int maxPly = 60;

    public HeatmapPanel(ChessStat stat) {
        this.stat = stat;
        setPreferredSize(new Dimension(500, 500));
    }

    public void setPiece(Piece piece) {
        this.piece = piece;
        repaint();
    }

    public void setPly(int ply) {
        this.ply = ply;
        repaint();
    }

    public void setMaxPly(int maxPly) {
        this.maxPly = maxPly;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int size = Math.min(getWidth(), getHeight());
        int cell = size / 8;

        Map<String,Integer> map =
                stat.pieceCoordMapByPly.getOrDefault(ply, Map.of())
                        .getOrDefault(piece, Map.of());

        int total = map.values().stream().mapToInt(i -> i).sum();

        for (int rank = 8; rank >= 1; rank--) {
            for (int file = 0; file < 8; file++) {
                char f = (char) ('a' + file);
                String sq = "" + f + rank;

                int count = map.getOrDefault(sq, 0);
                //double pct = total == 0 ? 0 : (double) count / total;

                double max = map.values().stream().mapToInt(i -> i).max().orElse(1);
                double pct = count / (double) max;
                g.setColor(colorFor(pct));

                int x = file * cell;
                int y = (8 - rank) * cell;

                g.fillRect(x, y, cell, cell);

                // optional grid
                g.setColor(Color.BLACK);
                g.drawRect(x, y, cell, cell);
            }
        }

        // label
        g.setColor(Color.BLACK);
        g.drawString("Piece: " + piece + " | Ply: " + ply, 10, 15);
    }

    private Color colorFor(double v) {
        //v = Math.min(1.0, v * 8); // boost contrast
        v = Math.log(1 + v * 100) / Math.log(101);


        int r = (int)(255 * v);
        int b = (int)(255 * (1 - v));

        return new Color(r, 0, b);
    }
}
