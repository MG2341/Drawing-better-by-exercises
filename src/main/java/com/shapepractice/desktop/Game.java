package com.shapepractice.desktop;

import com.shapepractice.core.LevelManager;
import com.shapepractice.levels.LevelCatalog;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public final class Game {
    private Game() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Shape Practice");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new GamePanel(new LevelManager(LevelCatalog.levels())));
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
