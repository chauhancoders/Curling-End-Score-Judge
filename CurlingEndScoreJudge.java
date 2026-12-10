import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class CurlingEndScoreJudge extends JFrame {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CurlingEndScoreJudge().setVisible(true));
    }

    CurlingEndScoreJudge() {
        setTitle("Curling End Score Judge");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        HousePanel house = new HousePanel();
        add(house, BorderLayout.CENTER);

        JButton calcBtn = new JButton("Calculate Score");
        JLabel resultLabel = new JLabel("Press 'Calculate Score' to judge the end.", SwingConstants.CENTER);
        resultLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

        calcBtn.addActionListener(e -> {
            String result = house.calculateScore();
            resultLabel.setText(result);
        });

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(calcBtn, BorderLayout.NORTH);
        bottom.add(resultLabel, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        setSize(520, 580);
        setLocationRelativeTo(null);
    }

    // ---------------------------------------------------------------
    // Stone data class
    // ---------------------------------------------------------------
    static class Stone {
        int x, y;
        Color color;
        static final int R = 18;

        Stone(int x, int y, Color color) {
            this.x = x;
            this.y = y;
            this.color = color;
        }

        boolean contains(int px, int py) {
            int dx = px - x, dy = py - y;
            return dx * dx + dy * dy <= R * R;
        }

        void draw(Graphics2D g) {
            g.setColor(color);
            g.fillOval(x - R, y - R, R * 2, R * 2);
            g.setColor(Color.BLACK);
            g.setStroke(new BasicStroke(2));
            g.drawOval(x - R, y - R, R * 2, R * 2);
        }
    }

    // ---------------------------------------------------------------
    // House panel — draws target + handles drag
    // ---------------------------------------------------------------
    static class HousePanel extends JPanel {

        static final int CX = 240, CY = 230; // target centre
        static final int[] RADII = {110, 83, 55, 28}; // ring radii
        static final Color[] RING_COLORS = {
            new Color(0, 102, 204),
            new Color(255, 255, 255),
            new Color(220, 0, 0),
            new Color(255, 255, 255)
        };

        List<Stone> stones = new ArrayList<>();
        Stone dragging = null;
        int dragOffX, dragOffY;

        HousePanel() {
            setBackground(new Color(200, 230, 255));
            setPreferredSize(new Dimension(480, 460));

            stones.add(new Stone(CX - 60, CY - 40, Color.RED));
            stones.add(new Stone(CX + 50, CY + 30, Color.RED));
            stones.add(new Stone(CX - 30, CY + 60, Color.YELLOW));
            stones.add(new Stone(CX + 70, CY - 50, Color.YELLOW));

            addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent e) {
                    for (int i = stones.size() - 1; i >= 0; i--) {
                        Stone s = stones.get(i);
                        if (s.contains(e.getX(), e.getY())) {
                            dragging = s;
                            dragOffX = e.getX() - s.x;
                            dragOffY = e.getY() - s.y;
                            break;
                        }
                    }
                }
                public void mouseReleased(MouseEvent e) { dragging = null; }
            });

            addMouseMotionListener(new MouseMotionAdapter() {
                public void mouseDragged(MouseEvent e) {
                    if (dragging != null) {
                        dragging.x = e.getX() - dragOffX;
                        dragging.y = e.getY() - dragOffY;
                        repaint();
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Draw rings outermost → innermost
            for (int i = 0; i < RADII.length; i++) {
                g2.setColor(RING_COLORS[i]);
                int r = RADII[i];
                g2.fillOval(CX - r, CY - r, r * 2, r * 2);
                g2.setColor(Color.DARK_GRAY);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawOval(CX - r, CY - r, r * 2, r * 2);
            }

            // Button (tee) centre dot
            g2.setColor(Color.BLACK);
            g2.fillOval(CX - 4, CY - 4, 8, 8);

            // Draw stones
            for (Stone s : stones) s.draw(g2);

            // Legend
            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g2.setColor(Color.RED);
            g2.fillOval(14, 14, 14, 14);
            g2.setColor(Color.BLACK);
            g2.drawString("Red team", 32, 25);
            g2.setColor(Color.YELLOW.darker());
            g2.fillOval(14, 34, 14, 14);
            g2.setColor(Color.BLACK);
            g2.drawString("Yellow team", 32, 45);
            g2.drawString("Drag stones onto the house, then click Calculate Score.", 10, getHeight() - 10);
        }

        // ----------------------------------------------------------
        // Score calculation — standard curling end scoring
        // ----------------------------------------------------------
        String calculateScore() {
            double teeRadius = RADII[0]; // a stone must be within outermost ring

            record StoneDist(Color color, double dist) {}
            List<StoneDist> inHouse = new ArrayList<>();

            for (Stone s : stones) {
                double d = Math.hypot(s.x - CX, s.y - CY);
                if (d - Stone.R <= teeRadius) {   // stone counts if any part touches house
                    inHouse.add(new StoneDist(s.color, d));
                }
            }

            if (inHouse.isEmpty()) return "No stones in the house — no score this end.";

            // Find the closest stone
            inHouse.sort((a, b) -> Double.compare(a.dist(), b.dist()));
            Color closest = inHouse.get(0).color();

            // Count consecutive stones of that team closer than any opponent
            int points = 0;
            for (StoneDist sd : inHouse) {
                if (sd.color() == closest) points++;
                else break;
            }

            String team = (closest == Color.RED) ? "Red" : "Yellow";
            return team + " team scores " + points + " point" + (points > 1 ? "s" : "") + " this end!";
        }
    }
}
