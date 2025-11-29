import java.util.ArrayList;
import java.io.*;

public class Menu {
    private ArrayList<MenuItem> daftar = new ArrayList<>();

    public void tambah(MenuItem m) {
        daftar.add(m);
    }

    public void tampilkanMenu() {
        if (daftar.isEmpty()) {
            System.out.println("Menu kosong.");
            return;
        }
        System.out.println("\n== MENU RESTORAN ==");
        for (int i = 0; i < daftar.size(); i++) {
            System.out.print((i + 1) + ". ");
            daftar.get(i).tampilMenu(); // polymorphism
        }
    }

    public int jumlahItem() {
        return daftar.size();
    }

    public MenuItem getByIndex(int index) {
        return daftar.get(index); 
    }

    public ArrayList<Diskon> getSemuaDiskon() {
        ArrayList<Diskon> result = new ArrayList<>();
        for (MenuItem m : daftar) {
            if (m instanceof Diskon) result.add((Diskon) m);
        }
        return result;
    }

    public void simpanKeFile(String namaFile) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(namaFile))) {
            for (MenuItem m : daftar) {
                if (m instanceof Makanan) {
                    Makanan x = (Makanan) m;
                    bw.write("MAKANAN|" + x.getNama() + "|" + x.getHarga() + "|" +
                             x.getKategori() + "|" + x.getJenisMakanan());
                } else if (m instanceof Minuman) {
                    Minuman x = (Minuman) m;
                    bw.write("MINUMAN|" + x.getNama() + "|" + x.getHarga() + "|" +
                             x.getKategori() + "|" + x.getJenisMinuman());
                } else if (m instanceof Diskon) {
                    Diskon x = (Diskon) m;
                    bw.write("DISKON|" + x.getNama() + "|" + x.getHarga() + "|" +
                             x.getKategori() + "|" + x.getPersen());
                }
                bw.newLine();
            }
        }
    }

    public void muatDariFile(String namaFile) throws IOException {
        daftar.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(namaFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|");
                if (p.length < 5) continue;

                String tipe = p[0];
                String nama = p[1];
                double harga = Double.parseDouble(p[2]);
                String kategori = p[3];
                String extra = p[4];

                if (tipe.equals("MAKANAN")) {
                    daftar.add(new Makanan(nama, harga, kategori, extra));
                } else if (tipe.equals("MINUMAN")) {
                    daftar.add(new Minuman(nama, harga, kategori, extra));
                } else if (tipe.equals("DISKON")) {
                    double persen = Double.parseDouble(extra);
                    daftar.add(new Diskon(nama, harga, kategori, persen));
                }
            }
        }
    }
}
