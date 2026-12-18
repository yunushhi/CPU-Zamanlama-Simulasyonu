import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;

public class CPUZamanlamaSimulasyonu extends JFrame {

    private final DefaultTableModel islemModeli;
    private final JTable islemTablosu;
    private final JComboBox<String> algoritmaKutusu;
    private int sonrakiSira = 0;

    public CPUZamanlamaSimulasyonu() {
        setTitle("CPU Zamanlama Simülasyonu");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel baslik = new JLabel("CPU Zamanlama Simülasyonu", SwingConstants.CENTER);
        baslik.setFont(new Font("Arial", Font.BOLD, 24));
        baslik.setBorder(BorderFactory.createEmptyBorder(15, 5, 10, 5));
        add(baslik, BorderLayout.NORTH);

        String[] sutunlar = {"İşlem Adı", "Geliş Zamanı", "Çalışma Süresi"};
        islemModeli = new DefaultTableModel(sutunlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        islemTablosu = new JTable(islemModeli);
        islemTablosu.setRowHeight(28);
        add(new JScrollPane(islemTablosu), BorderLayout.CENTER);

        JPanel altPanel = new JPanel(new BorderLayout(8, 8));

        JPanel eklemePaneli = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        JTextField adAlani = new JTextField(7);
        JTextField gelisAlani = new JTextField(5);
        JTextField sureAlani = new JTextField(5);

        eklemePaneli.add(new JLabel("İşlem Adı:"));
        eklemePaneli.add(adAlani);
        eklemePaneli.add(new JLabel("Geliş Zamanı:"));
        eklemePaneli.add(gelisAlani);
        eklemePaneli.add(new JLabel("Çalışma Süresi:"));
        eklemePaneli.add(sureAlani);

        JButton ekleButonu = new JButton("İşlem Ekle");
        eklemePaneli.add(ekleButonu);

        JButton silButonu = new JButton("Seçili İşlemi Sil");
        eklemePaneli.add(silButonu);

        altPanel.add(eklemePaneli, BorderLayout.NORTH);

        JPanel kontrolPaneli = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        algoritmaKutusu = new JComboBox<>(new String[]{
                "FCFS", "SJF", "Round Robin"
        });
        JButton baslatButonu = new JButton("Simülasyonu Başlat");

        kontrolPaneli.add(new JLabel("Zamanlama Algoritması:"));
        kontrolPaneli.add(algoritmaKutusu);
        kontrolPaneli.add(baslatButonu);
        altPanel.add(kontrolPaneli, BorderLayout.SOUTH);

        add(altPanel, BorderLayout.SOUTH);

        ekleButonu.addActionListener(e -> {
            String ad = adAlani.getText().trim();
            String gelisMetni = gelisAlani.getText().trim();
            String sureMetni = sureAlani.getText().trim();

            if (ad.isEmpty() || gelisMetni.isEmpty() || sureMetni.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Lütfen tüm alanları doldurun.",
                        "Eksik Bilgi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int gelis = Integer.parseInt(gelisMetni);
                int sure = Integer.parseInt(sureMetni);

                if (gelis < 0 || sure <= 0) {
                    JOptionPane.showMessageDialog(this,
                            "Geliş zamanı 0 veya daha büyük, çalışma süresi 0'dan büyük olmalıdır.");
                    return;
                }

                for (int i = 0; i < islemModeli.getRowCount(); i++) {
                    if (islemModeli.getValueAt(i, 0).toString().equalsIgnoreCase(ad)) {
                        JOptionPane.showMessageDialog(this,
                                "Bu işlem adı zaten kullanılıyor.");
                        return;
                    }
                }

                islemModeli.addRow(new Object[]{ad, gelis, sure});
                adAlani.setText("");
                gelisAlani.setText("");
                sureAlani.setText("");
                adAlani.requestFocus();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Geliş zamanı ve çalışma süresi tam sayı olmalıdır.");
            }
        });

        silButonu.addActionListener(e -> {
            int seciliSatir = islemTablosu.getSelectedRow();
            if (seciliSatir == -1) {
                JOptionPane.showMessageDialog(this,
                        "Lütfen silmek için tablodan bir işlem seçin.");
                return;
            }
            islemModeli.removeRow(seciliSatir);
        });

        baslatButonu.addActionListener(e -> simulasyonuBaslat());
        setVisible(true);
    }

    private void simulasyonuBaslat() {
        if (islemModeli.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Önce en az bir işlem eklemelisiniz.");
            return;
        }

        List<Islem> islemler = new ArrayList<>();
        for (int i = 0; i < islemModeli.getRowCount(); i++) {
            String ad = islemModeli.getValueAt(i, 0).toString();
            int gelis = Integer.parseInt(islemModeli.getValueAt(i, 1).toString());
            int sure = Integer.parseInt(islemModeli.getValueAt(i, 2).toString());
            islemler.add(new Islem(ad, gelis, sure, i));
        }

        String algoritma = algoritmaKutusu.getSelectedItem().toString();
        List<Parca> gantt = new ArrayList<>();
        Sonuc[] sonuclar = new Sonuc[islemler.size()];

        if (algoritma.equals("FCFS")) {
            fcfs(islemler, gantt, sonuclar);
        } else if (algoritma.equals("SJF")) {
            sjf(islemler, gantt, sonuclar);
        } else {
            String cevap = JOptionPane.showInputDialog(this,
                    "Round Robin için zaman dilimini (Quantum) girin:", "2");
            if (cevap == null) return;

            try {
                int quantum = Integer.parseInt(cevap.trim());
                if (quantum <= 0) {
                    JOptionPane.showMessageDialog(this,
                            "Quantum 0'dan büyük olmalıdır.");
                    return;
                }
                roundRobin(islemler, gantt, sonuclar, quantum);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Quantum değeri tam sayı olmalıdır.");
                return;
            }
        }

        sonucPenceresi(algoritma, gantt, sonuclar, islemler);
    }

    private void fcfs(List<Islem> islemler, List<Parca> gantt, Sonuc[] sonuclar) {
        List<Islem> sirali = new ArrayList<>(islemler);
        sirali.sort(Comparator.comparingInt((Islem i) -> i.gelis)
                .thenComparingInt(i -> i.sira));

        int zaman = 0;
        for (Islem islem : sirali) {
            if (zaman < islem.gelis) {
                gantt.add(new Parca("BOŞ", zaman, islem.gelis));
                zaman = islem.gelis;
            }

            int baslangic = zaman;
            zaman += islem.sure;
            gantt.add(new Parca(islem.ad, baslangic, zaman));
            sonuclar[islem.sira] = new Sonuc(zaman, islem.gelis, islem.sure);
        }
    }

    // Kesmesiz SJF: CPU boşaldığında hazır işlemler arasından en kısa olan seçilir.
    private void sjf(List<Islem> islemler, List<Parca> gantt, Sonuc[] sonuclar) {
        boolean[] tamamlandi = new boolean[islemler.size()];
        int zaman = 0;
        int sayac = 0;

        while (sayac < islemler.size()) {
            Islem secilen = null;

            for (Islem islem : islemler) {
                if (!tamamlandi[islem.sira] && islem.gelis <= zaman) {
                    if (secilen == null
                            || islem.sure < secilen.sure
                            || (islem.sure == secilen.sure && islem.gelis < secilen.gelis)
                            || (islem.sure == secilen.sure && islem.gelis == secilen.gelis
                            && islem.sira < secilen.sira)) {
                        secilen = islem;
                    }
                }
            }

            if (secilen == null) {
                int sonrakiGelis = Integer.MAX_VALUE;
                for (Islem islem : islemler) {
                    if (!tamamlandi[islem.sira]) {
                        sonrakiGelis = Math.min(sonrakiGelis, islem.gelis);
                    }
                }
                gantt.add(new Parca("BOŞ", zaman, sonrakiGelis));
                zaman = sonrakiGelis;
                continue;
            }

            int baslangic = zaman;
            zaman += secilen.sure;
            gantt.add(new Parca(secilen.ad, baslangic, zaman));
            sonuclar[secilen.sira] = new Sonuc(zaman, secilen.gelis, secilen.sure);
            tamamlandi[secilen.sira] = true;
            sayac++;
        }
    }

    private void roundRobin(List<Islem> islemler, List<Parca> gantt,
                            Sonuc[] sonuclar, int quantum) {
        List<Islem> sirali = new ArrayList<>(islemler);
        sirali.sort(Comparator.comparingInt((Islem i) -> i.gelis)
                .thenComparingInt(i -> i.sira));

        int[] kalan = new int[islemler.size()];
        for (Islem islem : islemler) {
            kalan[islem.sira] = islem.sure;
        }

        Queue<Islem> kuyruk = new ArrayDeque<>();
        int zaman = 0;
        int sonraki = 0;
        int tamamlanan = 0;

        while (tamamlanan < islemler.size()) {
            if (kuyruk.isEmpty()) {
                if (sonraki < sirali.size() && zaman < sirali.get(sonraki).gelis) {
                    int yeniZaman = sirali.get(sonraki).gelis;
                    gantt.add(new Parca("BOŞ", zaman, yeniZaman));
                    zaman = yeniZaman;
                }

                while (sonraki < sirali.size() && sirali.get(sonraki).gelis <= zaman) {
                    kuyruk.add(sirali.get(sonraki));
                    sonraki++;
                }
            }

            Islem islem = kuyruk.poll();
            if (islem == null) continue;

            int calisma = Math.min(quantum, kalan[islem.sira]);
            int baslangic = zaman;
            zaman += calisma;
            kalan[islem.sira] -= calisma;
            gantt.add(new Parca(islem.ad, baslangic, zaman));

            // Çalışma dilimi sırasında gelen işlemleri, çalışan işlem kuyruğa dönmeden önce ekle.
            while (sonraki < sirali.size() && sirali.get(sonraki).gelis <= zaman) {
                kuyruk.add(sirali.get(sonraki));
                sonraki++;
            }

            if (kalan[islem.sira] > 0) {
                kuyruk.add(islem);
            } else {
                tamamlanan++;
                sonuclar[islem.sira] = new Sonuc(zaman, islem.gelis, islem.sure);
            }
        }
    }

    private void sonucPenceresi(String algoritma, List<Parca> gantt,
                                Sonuc[] sonuclar, List<Islem> islemler) {
        JDialog pencere = new JDialog(this, "Simülasyon Sonuçları", true);
        pencere.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        pencere.setSize(1000, 650);
        pencere.setMinimumSize(new Dimension(750, 500));
        pencere.setLocationRelativeTo(this);
        pencere.setLayout(new BorderLayout(10, 10));

        JLabel baslik = new JLabel(algoritma + " - Simülasyon Sonuçları",
                SwingConstants.CENTER);
        baslik.setFont(new Font("Arial", Font.BOLD, 20));
        baslik.setForeground(new Color(40, 100, 180));
        baslik.setBorder(BorderFactory.createEmptyBorder(12, 5, 8, 5));
        pencere.add(baslik, BorderLayout.NORTH);

        JPanel ortaPanel = new JPanel(new BorderLayout());
        GanttPanel ganttPanel = new GanttPanel(gantt);
        JScrollPane grafikKaydirma = new JScrollPane(ganttPanel,
                JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        grafikKaydirma.setPreferredSize(new Dimension(950, 175));
        grafikKaydirma.setBorder(BorderFactory.createTitledBorder("Gantt Şeması"));
        ortaPanel.add(grafikKaydirma, BorderLayout.CENTER);

        String[] sutunlar = {"İşlem", "Geliş Zamanı", "Çalışma Süresi",
                "Bitiş Zamanı", "Tamamlanma Süresi", "Bekleme Süresi"};
        DefaultTableModel sonucModeli = new DefaultTableModel(sutunlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        double toplamBekleme = 0;
        double toplamTamamlanma = 0;

        for (Islem islem : islemler) {
            Sonuc sonuc = sonuclar[islem.sira];
            sonucModeli.addRow(new Object[]{
                    islem.ad, islem.gelis, islem.sure,
                    sonuc.bitis, sonuc.tamamlanma, sonuc.bekleme
            });
            toplamBekleme += sonuc.bekleme;
            toplamTamamlanma += sonuc.tamamlanma;
        }

        JTable sonucTablosu = new JTable(sonucModeli);
        sonucTablosu.setRowHeight(25);
        sonucTablosu.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        JScrollPane tabloKaydirma = new JScrollPane(sonucTablosu);
        tabloKaydirma.setBorder(BorderFactory.createTitledBorder("İşlem Sonuçları"));
        tabloKaydirma.setPreferredSize(new Dimension(950, 260));

        JPanel altPanel = new JPanel(new BorderLayout(5, 5));
        altPanel.add(tabloKaydirma, BorderLayout.CENTER);

        JPanel ortalamaPaneli = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 8));
        double ortalamaBekleme = toplamBekleme / islemler.size();
        double ortalamaTamamlanma = toplamTamamlanma / islemler.size();
        ortalamaPaneli.add(new JLabel(String.format("Ortalama Bekleme: %.2f",
                ortalamaBekleme)));
        ortalamaPaneli.add(new JLabel(String.format("Ortalama Tamamlanma: %.2f",
                ortalamaTamamlanma)));
        altPanel.add(ortalamaPaneli, BorderLayout.SOUTH);

        ortaPanel.add(altPanel, BorderLayout.SOUTH);
        pencere.add(ortaPanel, BorderLayout.CENTER);
        pencere.setVisible(true);
    }

    private static class Islem {
        String ad;
        int gelis;
        int sure;
        int sira;

        Islem(String ad, int gelis, int sure, int sira) {
            this.ad = ad;
            this.gelis = gelis;
            this.sure = sure;
            this.sira = sira;
        }
    }

    private static class Sonuc {
        int bitis;
        int tamamlanma;
        int bekleme;

        Sonuc(int bitis, int gelis, int sure) {
            this.bitis = bitis;
            this.tamamlanma = bitis - gelis;
            this.bekleme = this.tamamlanma - sure;
        }
    }

    private static class Parca {
        String ad;
        int baslangic;
        int bitis;

        Parca(String ad, int baslangic, int bitis) {
            this.ad = ad;
            this.baslangic = baslangic;
            this.bitis = bitis;
        }
    }

    private static class GanttPanel extends JPanel {
        private final List<Parca> parcalar;
        private final Color[] renkler = {
                new Color(80, 150, 220),
                new Color(80, 180, 130),
                new Color(230, 170, 70),
                new Color(170, 120, 210),
                new Color(220, 110, 110),
                new Color(90, 180, 190)
        };

        GanttPanel(List<Parca> parcalar) {
            this.parcalar = new ArrayList<>(parcalar);

            int toplamZaman = 0;
            for (Parca p : parcalar) {
                toplamZaman = Math.max(toplamZaman, p.bitis);
            }

            int olcek = 55;
            int gerekliGenislik = 80 + toplamZaman * olcek;
            setPreferredSize(new Dimension(Math.max(750, gerekliGenislik), 145));
            setMinimumSize(new Dimension(750, 145));
            setBackground(Color.WHITE);
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D grafik = (Graphics2D) g.create();

            grafik.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            int x = 40;
            int y = 30;
            int yukseklik = 45;
            int olcek = 55;

            grafik.setFont(new Font("Arial", Font.BOLD, 13));

            if (parcalar.isEmpty()) {
                grafik.drawString("Gösterilecek işlem bulunamadı.", x, y + 25);
                grafik.dispose();
                return;
            }

            for (Parca p : parcalar) {
                int sure = p.bitis - p.baslangic;
                int genislik = Math.max(1, sure * olcek);

                if ("BOŞ".equals(p.ad)) {
                    grafik.setColor(new Color(225, 225, 225));
                } else {
                    int renkIndex = Math.floorMod(p.ad.hashCode(), renkler.length);
                    grafik.setColor(renkler[renkIndex]);
                }

                grafik.fillRoundRect(x, y, genislik, yukseklik, 8, 8);
                grafik.setColor(Color.DARK_GRAY);
                grafik.drawRoundRect(x, y, genislik, yukseklik, 8, 8);

                FontMetrics fm = grafik.getFontMetrics();
                int yaziGenisligi = fm.stringWidth(p.ad);
                grafik.drawString(p.ad,
                        x + Math.max(3, (genislik - yaziGenisligi) / 2),
                        y + 27);

                grafik.drawString(String.valueOf(p.baslangic),
                        x - 3, y + yukseklik + 22);

                x += genislik;
            }

            Parca son = parcalar.get(parcalar.size() - 1);
            grafik.drawString(String.valueOf(son.bitis),
                    x - 3, y + yukseklik + 22);

            grafik.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(CPUZamanlamaSimulasyonu::new);
    }
}
