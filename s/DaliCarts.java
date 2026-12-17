import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.awt.event.MouseEvent;
import java.util.*;

public class DaliCarts extends JFrame {
    private final JPanel content = new AnimatedBackground(new BorderLayout(16, 16));
    private static final Color BEIGE = new Color(245, 235, 215);
    private static final Color BUTTON = new Color(255, 250, 240);
    private static final Color BUTTON_HOVER = new Color(226, 202, 165);
    private static final Color BROWN = new Color(78, 45, 22);
    private static final Color BORDER = new Color(200, 180, 150);
    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASS = "admin123";
    private final Color border = BORDER;
    private final String[] categories = {"Snack", "Beverage", "Personal Care",
        "Laundry Care", "Baby Products", "Dairy & Eggs", "Rice & Grains",
        "Frozen Foods", "Vegetables & Tubers"};
    private final Map<String, String> products = new LinkedHashMap<>();
    private final DefaultListModel<String> grocery = new DefaultListModel<>();
    private final DefaultListModel<String> history = new DefaultListModel<>();
    private final Map<String, Icon> icons = new HashMap<>();

    public DaliCarts() {
        super("DaliCarts - Smart Grocery");
        String[][] samples = {{"Hansel", "Piattos"}, {"Coke", "Water"},
            {"Colgate", "Soap"}, {"Surf", "Tide"}, {"Diapers", "Baby Wipes"},
            {"Milk", "Eggs"}, {"Rice", "Oats"}, {"Frozen Chicken", "Hotdog"},
            {"Carrot", "Potato"}};
        for (int i = 0; i < categories.length; i++) {
            for (String product : samples[i]) products.put(product, categories[i]);
        }
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(1000, 700);
        setMinimumSize(new Dimension(850, 640));
        setLocationRelativeTo(null);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) { exit(); }
        });
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(BEIGE);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, border));
        JPanel menu = new JPanel(new GridLayout(0, 1, 0, 8));
        menu.setBackground(BEIGE);
        menu.setBorder(BorderFactory.createEmptyBorder(8, 16, 16, 16));
        menu.add(button("Home", this::home));
        menu.add(button("Search Product", this::search));
        menu.add(button("Browse by Category", this::browse));
        menu.add(button("My Grocery List", this::grocery));
        menu.add(button("View Store Layout", () -> layout(Collections.emptySet())));
        menu.add(button("Search History", this::history));
        menu.add(button("Admin", this::adminLogin));
        menu.add(button("Exit", this::exit));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(new LogoPanel(), BorderLayout.NORTH);
        top.add(menu, BorderLayout.CENTER);
        sidebar.add(top, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        home();
    }

    private JLabel label(String text, int size, boolean bold) {
        JLabel l = new JLabel(text);
        l.setForeground(Color.BLACK);
        l.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
        return l;
    }

    private AnimatedButton button(String text, Runnable action) {
        AnimatedButton b = new AnimatedButton(text);
        b.setFont(new Font("SansSerif", Font.PLAIN, 14));
        b.setForeground(Color.BLACK);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> action.run());
        return b;
    }

    private static class LogoPanel extends JPanel {
        LogoPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(188, 124));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            double cx = getWidth() / 2.0;
            g2.setColor(BROWN);

            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new RoundRectangle2D.Double(cx - 26, 4, 52, 40, 8, 8));
            g2.draw(new Line2D.Double(cx, 44, cx, 51));
            g2.draw(new Line2D.Double(cx - 13, 52, cx + 13, 52));

            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D.Double cart = new Path2D.Double();
            cart.moveTo(cx - 17, 12);
            cart.lineTo(cx - 12, 12);
            cart.lineTo(cx - 7, 31);
            cart.lineTo(cx + 12, 31);
            g2.draw(cart);
            Path2D.Double basket = new Path2D.Double();
            basket.moveTo(cx - 11, 17);
            basket.lineTo(cx + 15, 17);
            basket.lineTo(cx + 12, 27);
            basket.lineTo(cx - 9, 27);
            basket.closePath();
            g2.draw(basket);
            g2.draw(new Line2D.Double(cx + 2, 17, cx + 2, 27));
            g2.draw(new Line2D.Double(cx - 10, 22, cx + 13.5, 22));
            g2.draw(new Ellipse2D.Double(cx - 6.2, 33.3, 4.4, 4.4));
            g2.draw(new Ellipse2D.Double(cx + 6.8, 33.3, 4.4, 4.4));

            String title = "DaliCart";
            int size = 40;
            Font font;
            FontMetrics fm;
            do {
                font = new Font("Serif", Font.BOLD, size--);
                fm = g2.getFontMetrics(font);
            } while (fm.stringWidth(title) > getWidth() - 12 && size > 10);
            g2.setFont(font);
            int titleWidth = fm.stringWidth(title);
            int baseline = 56 + fm.getAscent();
            g2.drawString(title, (int) (cx - titleWidth / 2.0), baseline);

            String tag = "SMART GROCERY";
            Font small = new Font("SansSerif", Font.BOLD, 10);
            FontMetrics sm = g2.getFontMetrics(small);
            g2.setFont(small);
            int letters = 0;
            for (char ch : tag.toCharArray()) letters += sm.charWidth(ch);
            double spacing = Math.max(1, Math.min(6, (titleWidth - letters) / (double) (tag.length() - 1)));
            double x = cx - (letters + spacing * (tag.length() - 1)) / 2.0;
            int tagBaseline = baseline + fm.getDescent() + 14;
            for (char ch : tag.toCharArray()) {
                g2.drawString(String.valueOf(ch), (float) x, tagBaseline);
                x += sm.charWidth(ch) + spacing;
            }
            g2.dispose();
        }
    }

    private static class AnimatedBackground extends JPanel {
        private static final int BUBBLES = 16;
        private final double[] bx = new double[BUBBLES];
        private final double[] by = new double[BUBBLES];
        private final double[] br = new double[BUBBLES];
        private final double[] bs = new double[BUBBLES];
        private final double[] bp = new double[BUBBLES];
        private double time = 0;
        private final javax.swing.Timer timer;

        AnimatedBackground(LayoutManager layout) {
            super(layout);
            Random rnd = new Random(7);
            for (int i = 0; i < BUBBLES; i++) {
                bx[i] = rnd.nextDouble();
                by[i] = rnd.nextDouble();
                br[i] = 0.03 + rnd.nextDouble() * 0.07;
                bs[i] = 0.02 + rnd.nextDouble() * 0.05;
                bp[i] = rnd.nextDouble() * Math.PI * 2;
            }
            timer = new javax.swing.Timer(33, e -> {
                time += 0.033;
                if (isShowing()) repaint();
            });
        }

        @Override
        public void addNotify() {
            super.addNotify();
            timer.start();
        }

        @Override
        public void removeNotify() {
            timer.stop();
            super.removeNotify();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            float shift = (float) (Math.sin(time * 0.5) * 0.5 + 0.5);
            g2.setPaint(new GradientPaint(w * shift * 0.4f, 0, new Color(252, 246, 232),
                w * (1 - shift * 0.4f), h, new Color(236, 218, 188)));
            g2.fillRect(0, 0, w, h);
            int base = Math.min(w, h);
            for (int i = 0; i < BUBBLES; i++) {
                double r = br[i] * base * 1.6;
                double travel = h + 2 * r;
                double y = h + r - ((by[i] * travel + time * bs[i] * h) % travel);
                double x = bx[i] * w + Math.sin(time * 0.6 + bp[i]) * 24;
                Color fill = i % 2 == 0 ? new Color(214, 185, 140, 55) : new Color(255, 255, 255, 80);
                g2.setColor(fill);
                g2.fill(new java.awt.geom.Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
                g2.setColor(new Color(200, 170, 125, 70));
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(new java.awt.geom.Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
            }
            g2.dispose();
        }
    }

    private static class AnimatedButton extends JButton {
        private float progress = 0f;
        private float target = 0f;
        private boolean highlighted = false;
        private final javax.swing.Timer timer;

        AnimatedButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setOpaque(false);
            timer = new javax.swing.Timer(15, e -> {
                if (progress < target) progress = Math.min(target, progress + 0.15f);
                else if (progress > target) progress = Math.max(target, progress - 0.15f);
                repaint();
                if (progress == target) ((javax.swing.Timer) e.getSource()).stop();
            });
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { animate(1f); }
                public void mouseExited(MouseEvent e) { animate(0f); }
            });
        }

        private void animate(float t) {
            target = t;
            timer.start();
        }

        void setHighlighted(boolean value) {
            highlighted = value;
            repaint();
        }

        private static Color blend(Color a, Color b, float t) {
            return new Color(
                (int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color base = highlighted ? new Color(235, 215, 180) : BUTTON;
            Color fill = blend(base, BUTTON_HOVER, progress);
            if (getModel().isPressed()) fill = fill.darker();
            int w = getWidth(), h = getHeight();
            g2.setColor(fill);
            g2.fillRoundRect(1, 1, w - 3, h - 3, 18, 18);
            g2.setStroke(new BasicStroke(highlighted ? 2.5f : 1f));
            g2.setColor(highlighted ? Color.BLACK : BORDER);
            g2.drawRoundRect(1, 1, w - 3, h - 3, 18, 18);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private JPanel panel(LayoutManager manager) {
        JPanel p = new JPanel(manager);
        p.setOpaque(false);
        return p;
    }

    private void page(String title, String subtitle, JComponent body) {
        content.removeAll();
        content.setBackground(BEIGE);
        content.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));
        JPanel header = panel(new GridLayout(0, 1, 0, 6));
        header.add(label(title, 28, true));
        header.add(label(subtitle, 14, false));
        content.add(header, BorderLayout.NORTH);
        content.add(body, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    private JScrollPane scroll(JComponent component) {
        JScrollPane s = new JScrollPane(component);
        s.setBorder(BorderFactory.createLineBorder(border));
        s.setOpaque(false);
        s.getViewport().setOpaque(false);
        s.getVerticalScrollBar().setUnitIncrement(16);
        return s;
    }

    private void home() {
        JPanel cards = panel(new GridLayout(2, 2, 14, 14));
        cards.add(button("Search Product", this::search));
        cards.add(button("Browse by Category", this::browse));
        cards.add(button("My Grocery List", this::grocery));
        cards.add(button("View Store Layout", () -> layout(Collections.emptySet())));
        page("Welcome to DaliCart!", "Find your groceries easily in our store.", cards);
    }

    private static String pictureKey(String product) {
        return product.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
    }

    private Icon productIcon(String product, String category, int size) {
        String cacheKey = product + "|" + category + "|" + size;
        Icon cached = icons.get(cacheKey);
        if (cached != null) return cached;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        int arc = size / 4;
        g.setClip(new RoundRectangle2D.Float(0, 0, size, size, arc, arc));
        BufferedImage photo = null;
        for (String ext : new String[]{".png", ".jpg", ".jpeg"}) {
            File f = new File("images", pictureKey(product) + ext);
            if (f.isFile()) {
                try { photo = ImageIO.read(f); } catch (Exception ignored) { }
                if (photo != null) break;
            }
        }
        if (photo != null) {
            double scale = Math.max((double) size / photo.getWidth(), (double) size / photo.getHeight());
            int w = (int) Math.round(photo.getWidth() * scale);
            int h = (int) Math.round(photo.getHeight() * scale);
            g.drawImage(photo, (size - w) / 2, (size - h) / 2, w, h, null);
        } else {
            float hue = Math.floorMod(product.toLowerCase(Locale.ROOT).hashCode(), 360) / 360f;
            g.setColor(Color.getHSBColor(hue, 0.28f, 0.97f));
            g.fillRect(0, 0, size, size);
            drawGlyph(g, category, size, Color.getHSBColor(hue, 0.65f, 0.55f),
                Color.getHSBColor(hue, 0.12f, 1f));
        }
        g.setClip(null);
        g.setColor(BORDER);
        g.setStroke(new BasicStroke(1.5f));
        g.draw(new RoundRectangle2D.Float(0.75f, 0.75f, size - 1.5f, size - 1.5f, arc, arc));
        g.dispose();
        Icon icon = new ImageIcon(img);
        icons.put(cacheKey, icon);
        return icon;
    }

    private static int px(double fraction, int size) {
        return (int) Math.round(fraction * size);
    }

    private static void drawGlyph(Graphics2D g, String category, int s, Color dark, Color light) {
        g.setColor(dark);
        g.setStroke(new BasicStroke(Math.max(2f, s / 16f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (category) {
            case "Snack":
                g.fillPolygon(new int[]{px(.30, s), px(.70, s), px(.76, s), px(.24, s)},
                    new int[]{px(.24, s), px(.24, s), px(.82, s), px(.82, s)}, 4);
                g.fillRect(px(.28, s), px(.17, s), px(.44, s), px(.07, s));
                g.setColor(light);
                g.fillOval(px(.38, s), px(.42, s), px(.24, s), px(.24, s));
                break;
            case "Beverage":
                g.fillRect(px(.42, s), px(.08, s), px(.16, s), px(.07, s));
                g.fillRoundRect(px(.43, s), px(.14, s), px(.14, s), px(.20, s), px(.04, s), px(.04, s));
                g.fillRoundRect(px(.32, s), px(.28, s), px(.36, s), px(.58, s), px(.14, s), px(.14, s));
                g.setColor(light);
                g.fillRect(px(.32, s), px(.50, s), px(.36, s), px(.16, s));
                break;
            case "Personal Care":
                g.fillRoundRect(px(.40, s), px(.08, s), px(.20, s), px(.14, s), px(.04, s), px(.04, s));
                g.fillPolygon(new int[]{px(.36, s), px(.64, s), px(.70, s), px(.30, s)},
                    new int[]{px(.20, s), px(.20, s), px(.84, s), px(.84, s)}, 4);
                g.setColor(light);
                g.fillRect(px(.36, s), px(.46, s), px(.28, s), px(.12, s));
                break;
            case "Laundry Care":
                g.drawRoundRect(px(.50, s), px(.14, s), px(.24, s), px(.22, s), px(.08, s), px(.08, s));
                g.fillRect(px(.34, s), px(.18, s), px(.16, s), px(.12, s));
                g.fillRoundRect(px(.26, s), px(.30, s), px(.48, s), px(.54, s), px(.12, s), px(.12, s));
                g.setColor(light);
                g.fillOval(px(.38, s), px(.46, s), px(.24, s), px(.24, s));
                break;
            case "Baby Products":
                g.fillArc(px(.40, s), px(.14, s), px(.20, s), px(.36, s), 0, 180);
                g.fillRect(px(.32, s), px(.32, s), px(.36, s), px(.08, s));
                g.fillRoundRect(px(.34, s), px(.38, s), px(.32, s), px(.46, s), px(.10, s), px(.10, s));
                g.setColor(light);
                for (int k = 0; k < 3; k++) g.fillRect(px(.46, s), px(.50 + k * .10, s), px(.14, s), px(.03, s));
                break;
            case "Dairy & Eggs":
                g.fillPolygon(new int[]{px(.30, s), px(.38, s), px(.62, s), px(.70, s)},
                    new int[]{px(.34, s), px(.16, s), px(.16, s), px(.34, s)}, 4);
                g.fillRect(px(.30, s), px(.34, s), px(.40, s), px(.50, s));
                g.setColor(light);
                g.fillOval(px(.40, s), px(.48, s), px(.20, s), px(.24, s));
                break;
            case "Rice & Grains":
                g.fillRect(px(.38, s), px(.16, s), px(.24, s), px(.06, s));
                g.fillRect(px(.42, s), px(.20, s), px(.16, s), px(.18, s));
                g.fillOval(px(.24, s), px(.34, s), px(.52, s), px(.52, s));
                g.setColor(light);
                g.drawLine(px(.50, s), px(.50, s), px(.50, s), px(.74, s));
                g.drawLine(px(.50, s), px(.58, s), px(.42, s), px(.52, s));
                g.drawLine(px(.50, s), px(.58, s), px(.58, s), px(.52, s));
                g.drawLine(px(.50, s), px(.68, s), px(.42, s), px(.62, s));
                g.drawLine(px(.50, s), px(.68, s), px(.58, s), px(.62, s));
                break;
            case "Frozen Foods":
                for (int k = 0; k < 3; k++) {
                    double dx = Math.cos(Math.PI * k / 3) * .30, dy = Math.sin(Math.PI * k / 3) * .30;
                    g.drawLine(px(.5 - dx, s), px(.5 - dy, s), px(.5 + dx, s), px(.5 + dy, s));
                }
                g.fillOval(px(.43, s), px(.43, s), px(.14, s), px(.14, s));
                break;
            case "Vegetables & Tubers":
                g.setColor(new Color(46, 125, 50));
                g.drawLine(px(.50, s), px(.32, s), px(.38, s), px(.12, s));
                g.drawLine(px(.50, s), px(.32, s), px(.50, s), px(.10, s));
                g.drawLine(px(.50, s), px(.32, s), px(.62, s), px(.12, s));
                g.setColor(dark);
                g.fillPolygon(new int[]{px(.36, s), px(.64, s), px(.50, s)},
                    new int[]{px(.30, s), px(.30, s), px(.90, s)}, 3);
                g.setColor(light);
                g.drawLine(px(.42, s), px(.46, s), px(.50, s), px(.46, s));
                g.drawLine(px(.46, s), px(.62, s), px(.54, s), px(.62, s));
                break;
            default:
                g.fillOval(px(.25, s), px(.25, s), px(.50, s), px(.50, s));
        }
    }

    private ListCellRenderer<Object> listRenderer(boolean withIcons) {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object value, int index,
                                                          boolean selected, boolean focus) {
                JLabel lb = (JLabel) super.getListCellRendererComponent(l, value, index, selected, false);
                String name = String.valueOf(value);
                String category = withIcons ? products.get(name) : null;
                lb.setIcon(category == null ? null : productIcon(name, category, 36));
                lb.setIconTextGap(12);
                lb.setOpaque(selected);
                lb.setBorder(BorderFactory.createEmptyBorder(2, 10, 2, 10));
                return lb;
            }
        };
    }

    private void choosePicture(String name) {
        if (JOptionPane.showConfirmDialog(this,
            "Add a picture for " + name + "?\nWithout one, an icon is drawn automatically.",
            "Product Picture", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Images", "png", "jpg", "jpeg", "gif"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            BufferedImage img = ImageIO.read(chooser.getSelectedFile());
            if (img == null) throw new java.io.IOException("Unsupported image");
            File dir = new File("images");
            dir.mkdirs();
            ImageIO.write(img, "png", new File(dir, pictureKey(name) + ".png"));
            icons.clear();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not use that picture.");
        }
    }

    private int aisle(String category) {
        return Arrays.asList(categories).indexOf(category) + 1;
    }

    private void addProduct(String product) {
        if (grocery.contains(product)) {
            JOptionPane.showMessageDialog(this, "Already in your grocery list.");
        } else {
            grocery.addElement(product);
            JOptionPane.showMessageDialog(this, product + " added to your grocery list.");
        }
    }

    private void results(JPanel rows, String query, String category) {
        rows.removeAll();
        int count = 0;
        for (String product : products.keySet()) {
            String c = products.get(product);
            if ((category == null || category.equals(c)) &&
                product.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))) {
                JPanel row = panel(new BorderLayout(12, 0));
                row.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, border));
                JLabel pic = new JLabel(productIcon(product, c, 60));
                pic.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
                row.add(pic, BorderLayout.WEST);
                JPanel details = panel(new GridLayout(2, 1, 0, 4));
                details.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 0));
                details.add(label(product, 16, true));
                details.add(label(c + " | Aisle " + aisle(c), 13, false));
                row.add(details, BorderLayout.CENTER);
                JPanel actions = panel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
                actions.add(button("Add", () -> addProduct(product)));
                actions.add(button("Locate", () -> layout(Collections.singleton(c))));
                row.add(actions, BorderLayout.EAST);
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
                rows.add(row);
                count++;
            }
        }
        if (count == 0) rows.add(label("No products found.", 15, false));
        rows.revalidate();
        rows.repaint();
    }

    private JPanel productRows() {
        JPanel rows = panel(new BorderLayout());
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        return rows;
    }

    private void search() {
        JPanel body = panel(new BorderLayout(0, 14));
        JTextField field = new JTextField();
        field.setFont(new Font("SansSerif", Font.PLAIN, 16));
        JPanel top = panel(new BorderLayout(10, 0));
        JPanel rows = productRows();
        Runnable run = () -> {
            String q = field.getText().trim();
            if (!q.isEmpty()) history.addElement(q);
            results(rows, q, null);
        };
        top.add(field, BorderLayout.CENTER);
        top.add(button("Search", run), BorderLayout.EAST);
        field.addActionListener(e -> run.run());
        body.add(top, BorderLayout.NORTH);
        body.add(scroll(rows), BorderLayout.CENTER);
        results(rows, "", null);
        page("Search Product", "Enter a product name to find its location.", body);
    }

    private void categoryPage(String category) {
        JPanel rows = productRows();
        results(rows, "", category);
        JPanel body = panel(new BorderLayout(0, 10));
        JPanel top = panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        top.add(button("Back to Categories", this::browse));
        body.add(top, BorderLayout.NORTH);
        body.add(scroll(rows), BorderLayout.CENTER);
        page(category, "Aisle " + aisle(category), body);
    }

    private void browse() {
        JPanel cards = panel(new GridLayout(3, 3, 12, 12));
        for (String c : categories) cards.add(button(c, () -> categoryPage(c)));
        page("Browse by Category", "Select a category to see its products.", cards);
    }

    private void grocery() {
        JPanel body = panel(new BorderLayout(0, 12));
        JList<String> list = new JList<>(grocery);
        list.setFont(new Font("SansSerif", Font.PLAIN, 16));
        list.setFixedCellHeight(46);
        list.setOpaque(false);
        list.setCellRenderer(listRenderer(true));
        body.add(scroll(list), BorderLayout.CENTER);
        JPanel actions = panel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(button("Remove Selected", () -> {
            if (list.isSelectionEmpty()) {
                JOptionPane.showMessageDialog(this, "Select a product first.");
                return;
            }
            for (String s : list.getSelectedValuesList()) grocery.removeElement(s);
        }));
        actions.add(button("Show Grocery Locations", () -> {
            Set<String> locations = new HashSet<>();
            for (int i = 0; i < grocery.size(); i++) locations.add(products.get(grocery.get(i)));
            layout(locations);
        }));
        body.add(actions, BorderLayout.SOUTH);
        page("My Grocery List", "Select items to remove or locate them in the store.", body);
    }

    private void layout(Set<String> selected) {
        JPanel body = panel(new BorderLayout(0, 16));
        JPanel cards = panel(new GridLayout(3, 3, 12, 12));
        for (int i = 0; i < categories.length; i++) {
            String c = categories[i];
            boolean marked = selected.contains(c);
            AnimatedButton b = button("<html><center><b>Aisle " + (i + 1) + "</b><br>" + c
                + (marked ? "<br><b>Selected</b>" : "") + "</center></html>", () -> categoryPage(c));
            if (marked) {
                b.setHighlighted(true);
            }
            cards.add(b);
        }
        body.add(cards, BorderLayout.CENTER);
        JPanel doors = panel(new GridLayout(1, 2));
        JLabel exit = label("Exit", 15, true);
        JLabel entrance = label("Entrance", 15, true);
        exit.setHorizontalAlignment(SwingConstants.CENTER);
        entrance.setHorizontalAlignment(SwingConstants.CENTER);
        doors.add(exit);
        doors.add(entrance);
        body.add(doors, BorderLayout.SOUTH);
        page("Store Layout", "Select an aisle to browse its products.", body);
    }

    private void history() {
        JPanel body = panel(new BorderLayout(0, 12));
        JList<String> list = new JList<>(history);
        list.setFont(new Font("SansSerif", Font.PLAIN, 16));
        list.setFixedCellHeight(36);
        list.setOpaque(false);
        list.setCellRenderer(listRenderer(false));
        body.add(scroll(list), BorderLayout.CENTER);
        JPanel actions = panel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(button("Clear History", () -> history.clear()));
        body.add(actions, BorderLayout.SOUTH);
        page("Search History", "Your previous product searches.", body);
    }

    private void adminLogin() {
        JTextField user = new JTextField(15);
        JPasswordField pass = new JPasswordField(15);
        JPanel form = panel(new GridLayout(2, 2, 8, 8));
        form.add(label("Username", 14, false)); form.add(user);
        form.add(label("Password", 14, false)); form.add(pass);
        while (true) {
            int result = JOptionPane.showConfirmDialog(this, form, "Admin Login",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;
            char[] typed = pass.getPassword();
            boolean ok = ADMIN_USER.equals(user.getText().trim()) && ADMIN_PASS.equals(new String(typed));
            Arrays.fill(typed, '\0');
            if (ok) {
                user.setText("");
                pass.setText("");
                admin();
                return;
            }
            JOptionPane.showMessageDialog(this, "Invalid username or password.",
                "Login Failed", JOptionPane.ERROR_MESSAGE);
            pass.setText("");
        }
    }

    private void admin() {
        JPanel actions = panel(new GridLayout(3, 1, 0, 12));
        actions.add(button("Add Product", this::adminAdd));
        actions.add(button("Remove Product", this::adminRemove));
        actions.add(button("Swap Aisles", this::swapAisles));
        JPanel body = panel(new BorderLayout());
        body.add(actions, BorderLayout.NORTH);
        page("Admin Dashboard", "Manage store products and aisle assignments.", body);
    }

    private void adminAdd() {
        String name = JOptionPane.showInputDialog(this, "Product name:");
        if (name == null || name.trim().isEmpty()) return;
        name = name.trim();
        for (String existing : products.keySet()) {
            if (existing.equalsIgnoreCase(name)) {
                JOptionPane.showMessageDialog(this, "Product already exists.");
                return;
            }
        }
        String c = (String) JOptionPane.showInputDialog(this, "Category:", "Add Product",
            JOptionPane.PLAIN_MESSAGE, null, categories, categories[0]);
        if (c != null) {
            products.put(name, c);
            choosePicture(name);
            JOptionPane.showMessageDialog(this, "Product added.");
        }
    }

    private void adminRemove() {
        if (products.isEmpty()) return;
        String name = (String) JOptionPane.showInputDialog(this, "Choose product:", "Remove Product",
            JOptionPane.PLAIN_MESSAGE, null, products.keySet().toArray(), null);
        if (name != null && JOptionPane.showConfirmDialog(this, "Remove " + name + "?",
            "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            products.remove(name);
            grocery.removeElement(name);
            JOptionPane.showMessageDialog(this, "Product removed.");
        }
    }

    private void swapAisles() {
        JComboBox<String> first = new JComboBox<>();
        JComboBox<String> second = new JComboBox<>();
        for (int i = 0; i < categories.length; i++) {
            String item = (i + 1) + " - " + categories[i];
            first.addItem(item);
            second.addItem(item);
        }
        second.setSelectedIndex(1);
        JPanel form = panel(new GridLayout(2, 2, 8, 8));
        form.add(label("First aisle", 14, false)); form.add(first);
        form.add(label("Second aisle", 14, false)); form.add(second);
        if (JOptionPane.showConfirmDialog(this, form, "Swap Aisles",
            JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            int x = first.getSelectedIndex(), y = second.getSelectedIndex();
            if (x == y) {
                JOptionPane.showMessageDialog(this, "Choose two different aisles.");
                return;
            }
            String temp = categories[x];
            categories[x] = categories[y];
            categories[y] = temp;
            JOptionPane.showMessageDialog(this, "Aisles swapped successfully.");
            layout(Collections.emptySet());
        }
    }

    private void exit() {
        if (JOptionPane.showConfirmDialog(this, "Exit DaliCart?", "Exit",
            JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
            catch (Exception ignored) { }
            UIManager.put("Panel.background", BEIGE);
            UIManager.put("OptionPane.background", BEIGE);
            UIManager.put("Button.background", BUTTON);
            UIManager.put("List.background", BEIGE);
            UIManager.put("List.selectionBackground", BUTTON_HOVER);
            UIManager.put("List.selectionForeground", Color.BLACK);
            new DaliCarts().setVisible(true);
        });
    }
}