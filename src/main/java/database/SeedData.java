package database;

import java.sql.SQLException;
import model.Barang;
import model.Cat;
import model.Keramik;
import model.Obeng;
import model.Paku;
import model.Palu;
import model.Pembeli;
import model.Penjual;
import model.Pipa;
import model.Semen;
import model.Toko;

/**
 * Jalankan SEKALI setelah schema.sql untuk mengisi data contoh (P.B. SURYADI + 22 barang).
 * Password di-hash dengan BCrypt oleh UserDAO.insert().
 *
 * Login contoh:
 *   admin@tokobangunan.com / Admin@1234
 *   budi@tokobangunan.com  / Budi@1234
 */
public class SeedData {
    public static void main(String[] args) throws Exception {
        UserDAO userDAO = new UserDAO();
        TokoDAO tokoDAO = new TokoDAO();
        BarangDAO barangDAO = new BarangDAO();

        if (userDAO.getUser().isEmpty()) {
            userDAO.insert(new Penjual("Admin Toko", "admin@tokobangunan.com", "Admin@1234"));
            userDAO.insert(new Penjual("Budi Santoso", "budi@tokobangunan.com", "Budi@1234"));
            userDAO.insert(new Pembeli("Pak Joko"));
            userDAO.insert(new Pembeli("Bu Sari"));
            System.out.println("Data user (penjual & pembeli) ditambahkan.");
        } else {
            System.out.println("Tabel users sudah berisi, dilewati.");
        }

        if (tokoDAO.getAll().isEmpty()) {
            Toko toko = new Toko("P.B. SURYADI", "Jln. Pekapuran II (d/h Songsi) No. 38, Jakarta Barat", "021-6312580");
            tokoDAO.insert(toko);

            // Cat
            Barang catSemprot = new Cat("Cat Semprot P.", "Pylox", 30000, "Putih", 0.4);
            catSemprot.setSatuan("bh");
            tambah(barangDAO, toko, catSemprot, 30);
            tambah(barangDAO, toko, new Cat("Cat Tembok Vinilex", "Nippon Paint", 165000, "Putih Salju", 5), 45);
            tambah(barangDAO, toko, new Cat("Cat Tembok Weatherbond", "Nippon Paint", 245000, "Abu-abu", 2.5), 25);
            tambah(barangDAO, toko, new Cat("Cat Tembok Putih", "Dulux", 185000, "Putih", 5), 50);
            tambah(barangDAO, toko, new Cat("Cat Kayu Coklat", "Avian", 65000, "Coklat", 1), 40);
            tambah(barangDAO, toko, new Cat("Cat Tembok Eksterior", "Jotun", 220000, "Krem", 2.5), 30);

            // Semen
            tambah(barangDAO, toko, new Semen("Semen Portland", "Tiga Roda", 62000, 40, "PCC"), 200);
            tambah(barangDAO, toko, new Semen("Semen Instan", "Holcim", 58000, 40, "PPC"), 150);
            tambah(barangDAO, toko, new Semen("Semen Portland", "Semen Gresik", 64000, 40, "PCC"), 180);

            // Keramik
            tambah(barangDAO, toko, new Keramik("Keramik Lantai", "Roman", 75000, "40x40 cm", "Polos"), 120);
            tambah(barangDAO, toko, new Keramik("Keramik Dinding", "Mulia", 68000, "25x40 cm", "Marmer"), 100);
            tambah(barangDAO, toko, new Keramik("Keramik Lantai Granit", "Platinum", 95000, "60x60 cm", "Abu Minimalis"), 80);

            // Pipa
            tambah(barangDAO, toko, new Pipa("Pipa PVC", "Rucika", 45000, "3 inch", 4), 80);
            tambah(barangDAO, toko, new Pipa("Pipa PVC", "Wavin", 32000, "1/2 inch", 4), 90);
            tambah(barangDAO, toko, new Pipa("Pipa PVC AW", "Maspion", 38000, "1 inch", 4), 70);

            // Perkakas: Paku, Palu, Obeng
            tambah(barangDAO, toko, new Paku("Paku Payung Kecil", "Lokal", 2000, "Besi Galvanis", "1 inch"), 150);
            tambah(barangDAO, toko, new Paku("Paku Beton", "Eagle", 28000, "Baja", "2 inch"), 100);
            tambah(barangDAO, toko, new Paku("Paku Kayu", "Lokal", 22000, "Baja", "3 inch"), 100);
            tambah(barangDAO, toko, new Palu("Palu Konde", "Tekiro", 55000, "Baja", 500), 25);
            tambah(barangDAO, toko, new Palu("Palu Kambing", "Krisbow", 65000, "Baja Karbon", 450), 30);
            tambah(barangDAO, toko, new Obeng("Obeng Plus", "Krisbow", 15000, "Baja Krom", "Phillips"), 60);
            tambah(barangDAO, toko, new Obeng("Obeng Minus", "Tekiro", 18000, "Baja Vanadium", "Slotted (-)"), 50);

            System.out.println("Data toko P.B. SURYADI dan 22 barang berhasil ditambahkan.");
        } else {
            System.out.println("Tabel toko sudah berisi, dilewati.");
        }
        System.out.println("Selesai.");
    }

    private static void tambah(BarangDAO dao, Toko toko, Barang b, int stok) throws SQLException {
        b.setStok(stok);
        dao.insert(b, toko.getId());
    }
}
