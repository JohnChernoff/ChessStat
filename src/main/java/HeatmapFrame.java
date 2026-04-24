import javax.swing.*;
import java.awt.*;

public class HeatmapFrame {

    public static void show(ChessStat stat) {
        JFrame frame = new JFrame("Chess Heatmap");
        HeatmapPanel panel = new HeatmapPanel(stat);

        // Controls
        JComboBox<Piece> pieceBox = new JComboBox<>(Piece.values());
        pieceBox.setSelectedItem(Piece.knight);

        JSlider plySlider = new JSlider(0, 100, 0);

        JButton playButton = new JButton("Play");

        // Layout
        JPanel controls = new JPanel();
        controls.add(new JLabel("Piece:"));
        controls.add(pieceBox);
        controls.add(new JLabel("Ply:"));
        controls.add(plySlider);
        controls.add(playButton);

        frame.setLayout(new BorderLayout());
        frame.add(panel, BorderLayout.CENTER);
        frame.add(controls, BorderLayout.SOUTH);

        // Events
        pieceBox.addActionListener(e ->
                panel.setPiece((Piece) pieceBox.getSelectedItem())
        );

        plySlider.addChangeListener(e ->
                panel.setPly(plySlider.getValue())
        );

        // Animation timer
        Timer timer = new Timer(120, e -> {
            int p = plySlider.getValue() + 2;
            if (p > plySlider.getMaximum()) p = 0;
            plySlider.setValue(p);
        });

        playButton.addActionListener(e -> {
            if (timer.isRunning()) {
                timer.stop();
                playButton.setText("Play");
            } else {
                timer.start();
                playButton.setText("Pause");
            }
        });

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setVisible(true);
    }
}

