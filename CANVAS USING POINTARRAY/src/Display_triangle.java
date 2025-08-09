import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class Display_triangle{
    private boolean eraserMode = false;
    private boolean penMode = false;
    private Color currentColor = Color.GREEN;

    ArrayList<line> lines = new ArrayList<>();
    private point startPoint = null;
    private point currentpreview = null;

    public void Display() {
        JFrame frame = new JFrame("LINES BY AHMEDULLAH");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 1000);
        frame.setLocationRelativeTo(null);

        JButton pickColorBtn = new JButton("Pick Color");
        pickColorBtn.addActionListener(e -> {
            Color chosen = JColorChooser.showDialog(frame, "Select a Color", currentColor);
            if (chosen != null) {
                currentColor = chosen;
            }
        });

        JButton eraserbtn = new JButton("Eraser");
        eraserbtn.addActionListener(e -> {
            eraserMode = true;
            penMode = false;
        });

        JButton penLine = new JButton("Pen");
        penLine.addActionListener(e -> {
            eraserMode = false;
            penMode = true;
        });

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                // Preview line
                if (startPoint != null && currentpreview != null) {
                    g.setColor(Color.GRAY);
                    g.drawLine(startPoint.x, startPoint.y, currentpreview.x, currentpreview.y);
                }

                // Draw stored lines
                for (line l : lines) {
                    g.setColor(l.color);
                    g.drawLine(l.start.x, l.start.y, l.end.x, l.end.y);
                }
            }
        };

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (penMode) {
                    startPoint = new point(e.getX(), e.getY());
                    currentpreview = startPoint;
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (penMode && startPoint != null) {
                    point endPoint = (e.isShiftDown())
                            ? new point(currentpreview.x, currentpreview.y)
                            : new point(e.getX(), e.getY());
                    add(startPoint, endPoint);
                    startPoint = null;
                    currentpreview = null;
                    panel.repaint();
                }
            }
        });

        panel.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (eraserMode) {
                    // Erase by removing lines near cursor
                    for (int i = 0; i < lines.size(); i++) {
                        line l = lines.get(i);
                        double dist = ptSegDist(
                                l.start.x, l.start.y,
                                l.end.x, l.end.y,
                                e.getX(), e.getY()
                        );
                        if (dist < 5) {
                            lines.remove(i);
                            i--;
                        }
                    }
                    panel.repaint();
                } else if (penMode) {
                    if (e.isShiftDown()) {
                        int saveX = Math.abs(e.getX() - startPoint.x);
                        int saveY = Math.abs(e.getY() - startPoint.y);
                        if (saveX >= saveY) {
                            currentpreview = new point(e.getX(), startPoint.y);
                        } else {
                            currentpreview = new point(startPoint.x, e.getY());
                        }
                    } else {
                        currentpreview = new point(e.getX(), e.getY());
                    }
                    panel.repaint();
                }
            }
        });

        frame.add(eraserbtn, BorderLayout.SOUTH);
        frame.add(penLine, BorderLayout.EAST);
        frame.add(pickColorBtn, BorderLayout.NORTH);
        frame.add(panel, BorderLayout.CENTER);
        frame.setVisible(true);
    }

    public void add(point p1, point p2) {
        lines.add(new line(p1, p2, currentColor));
    }

    // Correct parameter order
    private double ptSegDist(double x1, double y1, double x2, double y2, double px, double py) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        if (dx == 0 && dy == 0) {
            dx = px - x1;
            dy = py - y1;
            return Math.sqrt(dx * dx + dy * dy);
        }

        double t = ((px - x1) * dx + (py - y1) * dy) / (dx * dx + dy * dy);
        if (t < 0) {
            dx = px - x1;
            dy = py - y1;
        } else if (t > 1) {
            dx = px - x2;
            dy = py - y2;
        } else {
            double nearX = x1 + t * dx;
            double nearY = y1 + t * dy;
            dx = px - nearX;
            dy = py - nearY;
        }
        return Math.sqrt(dx * dx + dy * dy);
    }
}
