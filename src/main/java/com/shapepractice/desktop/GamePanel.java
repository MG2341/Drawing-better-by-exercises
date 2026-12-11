package com.shapepractice.desktop;

import com.shapepractice.core.DrawingResult;
import com.shapepractice.core.Level;
import com.shapepractice.core.LevelManager;
import com.shapepractice.core.LineChallenge;
import com.shapepractice.core.Point;
import com.shapepractice.core.Stroke;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class GamePanel extends JPanel implements KeyListener {
    private static final int WIDTH = 960;
    private static final int HEIGHT = 640;
    private static final Color BACKGROUND = new Color(27, 31, 42);
    private static final Color PANEL = new Color(40, 46, 61);
    private static final Color TEXT = new Color(235, 238, 245);
    private static final Color MUTED = new Color(167, 176, 195);
    private static final Color GREEN = new Color(83, 207, 135);
    private static final Color BLUE = new Color(88, 160, 240);
    private static final Color BRUSH = new Color(248, 190, 74);

    private final LevelManager manager;
    private final Stroke stroke = new Stroke();
    private boolean drawing;

    public GamePanel(LevelManager manager) {
        this.manager = manager;
        setPreferredSize(new java.awt.Dimension(WIDTH, HEIGHT));
        setFocusable(true);
        addKeyListener(this);
        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                if (!javax.swing.SwingUtilities.isLeftMouseButton(event)) {
                    return;
                }
                if (manager.state().lastResult() != null) {
                    if (manager.state().lastResult().passed() && manager.advance()) {
                        stroke.clear();
                    } else if (!manager.state().lastResult().passed()) {
                        manager.retry();
                        stroke.clear();
                    }
                }
                drawing = true;
                stroke.clear();
                stroke.add(new Point(event.getX(), event.getY()));
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                if (javax.swing.SwingUtilities.isLeftMouseButton(event)) {
                    drawing = false;
                }
            }

            @Override
            public void mouseDragged(MouseEvent event) {
                if (drawing) {
                    stroke.add(new Point(event.getX(), event.getY()));
                    repaint();
                }
            }
        };
        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(BACKGROUND);
            g.fillRect(0, 0, getWidth(), getHeight());
            drawGame(g);
        } finally {
            g.dispose();
        }
    }

    private void drawGame(Graphics2D g) {
        Level level = manager.currentLevel();
        g.setColor(TEXT);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 38));
        g.drawString("Shape Practice", 32, 54);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 28));
        g.drawString("Level " + level.number() + ": " + level.title(), 34, 96);
        g.setColor(MUTED);
        g.drawString(level.instruction(), 34, 130);
        g.drawString("Drag to draw  |  Enter: submit  |  C: clear  |  Esc: quit", 34, 166);

        drawGuide(g, level);

        var points = stroke.points();
        if (points.size() > 1) {
            g.setColor(BRUSH);
            g.setStroke(new BasicStroke(5));
            for (int index = 1; index < points.size(); index++) {
                Point first = points.get(index - 1);
                Point second = points.get(index);
                g.drawLine((int) first.x(), (int) first.y(), (int) second.x(), (int) second.y());
            }
        }

        DrawingResult result = manager.state().lastResult();
        if (result != null) {
            g.setColor(result.passed() ? GREEN : new Color(235, 110, 105));
            g.drawString(result.feedback() + " Score: " + result.score() + "/100", 34, HEIGHT - 70);
            g.setColor(TEXT);
            g.drawString(result.passed() ? "Click to continue." : "Click to retry.", 34, HEIGHT - 38);
        } else {
            g.setColor(PANEL);
            g.fillRoundRect(24, HEIGHT - 88, WIDTH - 48, 56, 8, 8);
            g.setColor(TEXT);
            g.drawString("Draw your line, then press Enter.", 42, HEIGHT - 54);
        }
    }

    private void drawDot(Graphics2D g, Point point, Color color) {
        g.setColor(color);
        g.fillOval((int) point.x() - 12, (int) point.y() - 12, 24, 24);
    }

    @Override
    public void keyPressed(KeyEvent event) {
        if (event.getKeyCode() == KeyEvent.VK_ESCAPE) {
            System.exit(0);
        } else if (event.getKeyCode() == KeyEvent.VK_C) {
            stroke.clear();
            manager.retry();
            repaint();
        } else if (event.getKeyCode() == KeyEvent.VK_ENTER && manager.state().lastResult() == null && !stroke.isEmpty()) {
            manager.submit(manager.currentLevel().challenge().evaluate(stroke.points()));
            repaint();
        }
    }

    private void drawGuide(Graphics2D g, Level level) {
        if (level.challenge() instanceof LineChallenge line) {
            g.setColor(new Color(80, 87, 105));
            g.setStroke(new BasicStroke(2));
            g.drawLine(
                    (int) line.start().x(),
                    (int) line.start().y(),
                    (int) line.end().x(),
                    (int) line.end().y()
            );
            drawDot(g, line.start(), GREEN);
            drawDot(g, line.end(), BLUE);
        }
    }

    @Override
    public void keyTyped(KeyEvent event) {
    }

    @Override
    public void keyReleased(KeyEvent event) {
    }
}
