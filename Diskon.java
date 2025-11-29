public class Diskon extends MenuItem {
    private double persen;

    public Diskon(String nama, double harga, String kategori, double persen) {
        super(nama, harga, kategori);
        this.persen = persen;
    }

    public double getPersen() {
        return persen;
    }

    public void setPersen(double persen) {
        this.persen = persen;
    }

    @Override
    public void tampilMenu() {
        System.out.printf("Diskon %-10s | %.2f%%%n", getNama(), persen);
    }
}
