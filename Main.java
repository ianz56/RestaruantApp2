import java.util.Scanner;
import java.io.*;

public class Main {
    private static final String FILE_MENU  = "menu.txt";
    private static final String FILE_STRUK = "struk.txt";

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        Menu menu = new Menu();

        try {
            menu.muatDariFile(FILE_MENU);
            System.out.println("Menu dimuat dari file.");
        } catch (IOException e) {
            System.out.println("Belum ada file menu, mulai dari kosong.");
        }

        Pesanan pesananTerakhir = null;
        boolean jalan = true;

        while (jalan) {
            System.out.println("\n=== Aplikasi Restoran ===");
            System.out.println("1. Tambah item menu");
            System.out.println("2. Tampilkan menu");
            System.out.println("3. Buat pesanan");
            System.out.println("4. Tampilkan struk dari file");
            System.out.println("0. Keluar");
            System.out.print("Pilih: ");

            String pilih = in.nextLine();

            switch (pilih) {
                case "1":
                    tambahItemMenu(in, menu);
                    try {
                        menu.simpanKeFile(FILE_MENU);
                        System.out.println("Menu langsung disimpan ke " + FILE_MENU);
                    } catch (IOException e) {
                        System.out.println("Gagal menyimpan menu: " + e.getMessage());
                    }
                    break;
                case "2":
                    menu.tampilkanMenu();
                    break;
                case "3":
                    pesananTerakhir = buatPesanan(in, menu);
                    if (pesananTerakhir != null) {
                        pesananTerakhir.tampilStruk();
                        try {
                            pesananTerakhir.simpanStrukKeFile(FILE_STRUK);
                            System.out.println("Struk disimpan ke " + FILE_STRUK);
                        } catch (IOException e) {
                            System.out.println("Gagal simpan struk: " + e.getMessage());
                        }
                    }
                    break;
                case "4":
                    tampilkanStrukDariFile(FILE_STRUK);
                    break;
                case "0":
                    jalan = false;
                    break;
                default:
                    System.out.println("Pilihan tidak valid.");
            }
        }

        try {
            menu.simpanKeFile(FILE_MENU);
            System.out.println("Menu disimpan ke " + FILE_MENU);
        } catch (IOException e) {
            System.out.println("Gagal simpan menu: " + e.getMessage());
        }

        in.close();
        System.out.println("Program selesai.");
    }


    private static double bacaDouble(Scanner in, String pesan) {
        while (true) {
            System.out.print(pesan);
            String s = in.nextLine();
            try {
                return Double.parseDouble(s);
            } catch (NumberFormatException e) {
                System.out.println("Harus angka, coba lagi.");
            }
        }
    }

    private static int bacaInt(Scanner in, String pesan) {
        while (true) {
            System.out.print(pesan);
            String s = in.nextLine();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Harus bilangan bulat, coba lagi.");
            }
        }
    }

    private static void tambahItemMenu(Scanner in, Menu menu) {
        System.out.println("\n== Tambah Item Menu ==");
        System.out.println("1. Makanan");
        System.out.println("2. Minuman");
        System.out.println("3. Diskon");
        System.out.print("Pilih jenis: ");
        String jenis = in.nextLine();

        System.out.print("Nama: ");
        String nama = in.nextLine();

        if (jenis.equals("3")) {
            double persen = bacaDouble(in, "Diskon (%): ");
            Diskon d = new Diskon(nama, 0.0, "Diskon", persen);
            menu.tambah(d);
            System.out.println("Diskon ditambahkan.");
        } else if (jenis.equals("1")) {
            double harga = bacaDouble(in, "Harga: ");
            System.out.print("Jenis makanan (utama/snack): ");
            String jm = in.nextLine();
            Makanan m = new Makanan(nama, harga, "Makanan", jm);
            menu.tambah(m);
            System.out.println("Makanan ditambahkan.");
        } else if (jenis.equals("2")) {
            double harga = bacaDouble(in, "Harga: ");
            System.out.print("Jenis minuman (panas/dingin): ");
            String jn = in.nextLine();
            Minuman m = new Minuman(nama, harga, "Minuman", jn);
            menu.tambah(m);
            System.out.println("Minuman ditambahkan.");
        } else {
            System.out.println("Jenis tidak dikenal.");
        }
    }

    private static Pesanan buatPesanan(Scanner in, Menu menu) {
        if (menu.jumlahItem() == 0) {
            System.out.println("Menu masih kosong.");
            return null;
        }

        Pesanan p = new Pesanan();

        boolean tambah = true;
        while (tambah) {
            System.out.println("\n== Buat Pesanan ==");
            menu.tampilkanMenu();
            int nomor = bacaInt(in, "Pilih nomor item (-1 selesai): ");

            if (nomor == -1) break;

            try {
                MenuItem item = menu.getByIndex(nomor - 1);
                if (item instanceof Diskon) {
                    System.out.println("Diskon tidak dipesan sebagai makanan/minuman.");
                } else {
                    int qty = bacaInt(in, "Jumlah: ");
                    p.tambahItem(item, qty);
                    System.out.println("Ditambahkan ke pesanan.");
                }
            } catch (IndexOutOfBoundsException e) {
                System.out.println("Item tidak ada (IndexOutOfBoundsException).");
            }
        }

        System.out.print("Pakai diskon? (y/n): ");
        String pakai = in.nextLine();
        if (pakai.equalsIgnoreCase("y")) {
            var diskonList = menu.getSemuaDiskon();
            if (diskonList.isEmpty()) {
                System.out.println("Belum ada diskon di menu.");
            } else {
                System.out.println("== Daftar Diskon ==");
                for (int i = 0; i < diskonList.size(); i++) {
                    System.out.print((i + 1) + ". ");
                    diskonList.get(i).tampilMenu();
                }
                int idx = bacaInt(in, "Pilih nomor diskon: ");
                try {
                    Diskon d = diskonList.get(idx - 1);
                    p.setDiskon(d);
                    System.out.println("Diskon diterapkan.");
                } catch (Exception e) {
                    System.out.println("Diskon tidak valid: " + e.getClass().getSimpleName());
                }
            }
        }

        if (p.jumlahItem() == 0) {
            System.out.println("Pesanan kosong.");
            return null;
        }

        return p;
    }

    private static void tampilkanStrukDariFile(String namaFile) {
        System.out.println("\n== STRUK DARI FILE ==");
        try (BufferedReader br = new BufferedReader(new FileReader(namaFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                System.out.println(line);
            }
        } catch (FileNotFoundException e) {
            System.out.println("File struk belum ada.");
        } catch (IOException e) {
            System.out.println("Gagal baca struk: " + e.getMessage());
        }
    }
}
