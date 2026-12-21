package gasrent.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;

/** Warna dan gaya bersama. */
final class Tema {
    static final Color UTAMA = new Color(0x4F46E5), LATAR = new Color(0xF3F4F6), GARIS = new Color(0xE5E7EB),
            TEKS = new Color(0x111827), ABU = new Color(0x6B7280), MERAH = new Color(0xDC2626);

    static Font font(int gaya, int ukuran) {
        return new Font("Segoe UI", gaya, ukuran);
    }

    static JLabel label(String teks, int gaya, int ukuran, Color warna) {
        JLabel l = new JLabel(teks);
        l.setFont(font(gaya, ukuran));
        l.setForeground(warna);
        return l;
    }

    static JPanel kartu(LayoutManager tata) {
        JPanel p = new JPanel(tata);
        p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(new LineBorder(GARIS, 1, true), new EmptyBorder(12, 16, 12, 16)));
        return p;
    }

    static JButton tombol(JButton b, Color latar, Color teks, Color garis) {
        b.setUI(new BasicButtonUI());
        b.setBackground(latar);
        b.setForeground(teks);
        b.setFont(font(Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new CompoundBorder(new LineBorder(garis, 1, true), new EmptyBorder(8, 18, 8, 18)));
        return b;
    }

    /** Menerapkan gaya ke semua komponen di dalam c. */
    static void gaya(Component c) {
        if (c instanceof JButton) {
            if (c.getParent() instanceof JComboBox || c.getParent() instanceof JSpinner
                    || c.getParent() instanceof JScrollBar) return;
            tombol((JButton) c, Color.WHITE, TEKS, GARIS);
            return;
        }
        if (c instanceof JPanel && !Color.WHITE.equals(c.getBackground())) c.setBackground(Color.WHITE);
        if (c instanceof JCheckBox || c instanceof JComboBox) c.setBackground(Color.WHITE);
        if (c instanceof JScrollPane) {
            ((JScrollPane) c).getViewport().setBackground(Color.WHITE);
            ((JScrollPane) c).setBorder(new LineBorder(GARIS));
        }
        if (c instanceof JTable) {
            JTable t = (JTable) c;
            t.setRowHeight(Math.max(38, t.getRowHeight()));
            t.setShowVerticalLines(false);
            t.setGridColor(GARIS);
            t.setSelectionBackground(new Color(0xE0E7FF));
            t.setSelectionForeground(TEKS);
            DefaultTableCellRenderer h = new DefaultTableCellRenderer();
            h.setBackground(new Color(0xF9FAFB));
            h.setForeground(ABU);
            h.setFont(font(Font.BOLD, 12));
            h.setBorder(new EmptyBorder(10, 8, 10, 8));
            t.getTableHeader().setDefaultRenderer(h);
        }
        if (c instanceof Container) for (Component anak : ((Container) c).getComponents()) gaya(anak);
    }

    /** Sel berbentuk "pill" berwarna untuk kolom jenis dan status. */
    static DefaultTableCellRenderer pill() {
        return new DefaultTableCellRenderer() {
            private Color isi;
            private boolean dipilih;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int k) {
                super.getTableCellRendererComponent(t, v, s, false, r, k);
                dipilih = s;
                String x = String.valueOf(v);
                int warna = x.equals("TERSEDIA") ? 0x16A34A : x.equals("DISEWA") ? 0xD97706
                        : x.equals("MOTOR") ? 0xBE185D : x.equals("MOBIL") ? 0x4338CA
                        : x.equals("VAN") ? 0x0F766E : 0xDC2626;
                setForeground(new Color(warna));
                isi = new Color(warna >> 16, (warna >> 8) & 255, warna & 255, 30);
                setText(x.charAt(0) + x.substring(1).toLowerCase());
                setFont(font(Font.BOLD, 12));
                setHorizontalAlignment(CENTER);
                setOpaque(false);
                return this;
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(dipilih ? new Color(0xE0E7FF) : Color.WHITE);
                g2.fillRect(0, 0, getWidth(), getHeight());
                int w = Math.min(getWidth() - 8, 90);
                g2.setColor(isi);
                g2.fillRoundRect((getWidth() - w) / 2, (getHeight() - 24) / 2, w, 24, 24, 24);
                g2.dispose();
                super.paintComponent(g);
            }
        };
    }
}
