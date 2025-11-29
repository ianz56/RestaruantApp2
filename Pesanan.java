import java.util.ArrayList;
import java.io.*;

public class Pesanan {
    private ArrayList<PesananItem> items = new ArrayList<>();
    private Diskon diskon;

    public void tambahItem(MenuItem m, int jumlah) {
        items.add(new PesananItem(m, jumlah));
    }

    public int jumlahItem() {
        return items.size();
    }

    public void setDiskon(Diskon d) {
        this.diskon = d;
    }

    public double hitungSubtotal() {
        double total = 0;
        for (PesananItem pi : items) {
            total += pi.getSubtotal();
        }
        return total;
    }

    public double hitungTotal() {
        double subtotal = hitungSubtotal();
        if (diskon != null) {
            double potongan = subtotal * diskon.getPersen() / 100.0;
            return subtotal - potongan;
        }
        return subtotal;
    }

    public void tampilStruk() {
        System.out.println("\n=== STRUK PESANAN ===");
        for (PesananItem pi : items) {
            System.out.printf("%-15s x%d  Rp%.0f%n",
                    pi.getItem().getNama(), pi.getJumlah(), pi.getSubtotal());
        }
        double subtotal = hitungSubtotal();
        System.out.println("---------------------------");
        System.out.printf("Subtotal : Rp%.0f%n", subtotal);

        if (diskon != null) {
            double potongan = subtotal * diskon.getPersen() / 100.0;
            System.out.printf("Diskon %s (%.2f%%) : -Rp%.0f%n",
                    diskon.getNama(), diskon.getPersen(), potongan);
        }

        System.out.printf("Total    : Rp%.0f%n", hitungTotal());
    }

    public void simpanStrukKeFile(String namaFile) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(namaFile))) {
            bw.write("=== STRUK PESANAN ===");
            bw.newLine();
            for (PesananItem pi : items) {
                bw.write(String.format("%-15s x%d  Rp%.0f",
                        pi.getItem().getNama(), pi.getJumlah(), pi.getSubtotal()));
                bw.newLine();
            }
            double subtotal = hitungSubtotal();
            bw.write("---------------------------");
            bw.newLine();
            bw.write(String.format("Subtotal : Rp%.0f", subtotal));
            bw.newLine();

            if (diskon != null) {
                double potongan = subtotal * diskon.getPersen() / 100.0;
                bw.write(String.format("Diskon %s (%.2f%%) : -Rp%.0f",
                        diskon.getNama(), diskon.getPersen(), potongan));
                bw.newLine();
            }

            bw.write(String.format("Total    : Rp%.0f", hitungTotal()));
            bw.newLine();
        }
    }
}
