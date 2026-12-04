import java.util.Locale;
import java.util.Scanner;

/**
 * Sistem Penentuan Kategori Berat Badan Berdasarkan BMI
 * Program console berbasis menu - Algoritma Pemrograman
 * Disusun oleh: Fauzan Arya Dewangga (NIM 2609076029) - Teknik Elektro
 */
public class BmiKategori {

    // ===== Konstanta =====
    static final double BATAS_KURUS = 18.5;    // BMI < 18.5  -> KURUS
    static final double BATAS_NORMAL = 25.0;   // BMI < 25.0  -> NORMAL
    static final double BATAS_BERLEBIH = 30.0; // BMI < 30.0  -> BERLEBIH, selebihnya OBESITAS
    static final double BMI_NORMAL_MAKS = 24.9;
    static final double MIN_BERAT = 10, MAX_BERAT = 300;   // kg
    static final double MIN_TINGGI = 50, MAX_TINGGI = 250; // cm
    static final double MIN_LAJU = 0.25, MAX_LAJU = 1.0;   // kg per minggu
    static final int MAX_DATA = 20;
    static final String[] NAMA_KATEGORI = {"KURUS", "NORMAL", "BERLEBIH", "OBESITAS"};

    static Scanner sc = new Scanner(System.in);

    // ===== Program utama =====
    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        int pilihan;
        do {
            tampilkanMenuUtama();
            pilihan = (int) Math.min(bacaNonNegatif("Pilih menu: "), 99);
            switch (pilihan) {
                case 1: menuCekBmi(); break;
                case 2: menuRekapKelompok(); break;
                case 3: menuTargetBerat(); break;
                case 4: tampilkanInfo(); break;
                case 5: System.out.println("Program selesai. Tetap jaga kesehatan!"); break;
                default:
                    System.out.println("[ERROR] Pilihan menu tidak valid! Pilih angka 1 - 5.");
            }
            if (pilihan != 5) {
                System.out.print("\nTekan Enter untuk kembali ke menu...");
                bacaBaris();
            }
        } while (pilihan != 5);
    }

    static void tampilkanMenuUtama() {
        System.out.println("\n=====================================================");
        System.out.println("   SISTEM PENENTUAN KATEGORI BERAT BADAN (BMI)");
        System.out.println("=====================================================");
        System.out.println("1. Cek BMI perorangan");
        System.out.println("2. Rekap BMI kelompok");
        System.out.println("3. Target berat badan dan estimasi waktu");
        System.out.println("4. Informasi program");
        System.out.println("5. Keluar");
        System.out.println("-----------------------------------------------------");
    }

    // ===== Menu 1: Cek BMI perorangan =====
    static void menuCekBmi() {
        System.out.println("\n--- CEK BMI PERORANGAN ---");
        double berat = bacaRentang("Berat badan (kg, 10 - 300): ", MIN_BERAT, MAX_BERAT);
        double tinggi = bacaRentang("Tinggi badan (cm, 50 - 250): ", MIN_TINGGI, MAX_TINGGI);

        double tinggiM = tinggi / 100.0;                  // cm -> meter
        double bmi = berat / (tinggiM * tinggiM);         // rumus BMI
        double beratMin = BATAS_KURUS * tinggiM * tinggiM;
        double beratMaks = BMI_NORMAL_MAKS * tinggiM * tinggiM;
        String kategori = NAMA_KATEGORI[indexKategori(bmi)];

        System.out.println("\n--- HASIL ---");
        System.out.printf("Berat / Tinggi        : %.1f kg / %.1f cm%n", berat, tinggi);
        System.out.printf("Nilai BMI             : %.2f%n", bmi);
        System.out.println("Kategori              : " + kategori);
        System.out.printf("Rentang berat normal  : %.1f - %.1f kg%n", beratMin, beratMaks);
        if (bmi < BATAS_KURUS) {
            System.out.printf("Perlu naik            : %.1f kg%n", beratMin - berat);
        } else if (bmi >= BATAS_NORMAL) {
            System.out.printf("Perlu turun           : %.1f kg%n", berat - beratMaks);
        } else {
            System.out.println("Berat badan Anda sudah berada pada rentang normal.");
        }
        System.out.println("Saran                 : " + saranKategori(kategori));
    }

    // ===== Menu 2: Rekap BMI kelompok =====
    static void menuRekapKelompok() {
        System.out.println("\n--- REKAP BMI KELOMPOK ---");
        int n = bacaJumlah("Jumlah orang (1 - 20): ", MAX_DATA);

        String[] nama = new String[n];
        double[] bmi = new double[n];
        int[] jumlahKategori = new int[4];
        double total = 0;
        int idxMin = 0, idxMax = 0;

        for (int k = 0; k < n; k++) {
            System.out.println("\nData orang ke-" + (k + 1));
            nama[k] = bacaNama("Nama: ");
            double berat = bacaRentang("Berat badan (kg, 10 - 300): ", MIN_BERAT, MAX_BERAT);
            double tinggi = bacaRentang("Tinggi badan (cm, 50 - 250): ", MIN_TINGGI, MAX_TINGGI);
            double tinggiM = tinggi / 100.0;
            bmi[k] = berat / (tinggiM * tinggiM);

            total += bmi[k];
            jumlahKategori[indexKategori(bmi[k])]++;
            if (bmi[k] < bmi[idxMin]) idxMin = k;
            if (bmi[k] > bmi[idxMax]) idxMax = k;
        }

        double rata = total / n;
        double persenNormal = jumlahKategori[1] * 100.0 / n;

        System.out.println("\n--- TABEL HASIL ---");
        System.out.printf("%-4s %-16s %8s  %s%n", "No", "Nama", "BMI", "Kategori");
        for (int k = 0; k < n; k++) {
            System.out.printf("%-4d %-16s %8.2f  %s%n", k + 1, nama[k], bmi[k],
                    NAMA_KATEGORI[indexKategori(bmi[k])]);
        }

        System.out.println("\n--- REKAPITULASI ---");
        System.out.println("Jumlah orang          : " + n);
        System.out.printf("Rata-rata BMI         : %.2f%n", rata);
        System.out.printf("BMI terendah          : %.2f (%s)%n", bmi[idxMin], nama[idxMin]);
        System.out.printf("BMI tertinggi         : %.2f (%s)%n", bmi[idxMax], nama[idxMax]);
        for (int j = 0; j < 4; j++) {
            System.out.printf("Jumlah %-14s : %d orang%n", NAMA_KATEGORI[j], jumlahKategori[j]);
        }
        System.out.printf("Persentase normal     : %.1f%%%n", persenNormal);
        System.out.println("Status kelompok       : " + klasifikasiKelompok(persenNormal));
    }

    // ===== Menu 3: Target berat badan dan estimasi waktu =====
    static void menuTargetBerat() {
        System.out.println("\n--- TARGET BERAT BADAN DAN ESTIMASI WAKTU ---");
        double berat = bacaRentang("Berat badan (kg, 10 - 300): ", MIN_BERAT, MAX_BERAT);
        double tinggi = bacaRentang("Tinggi badan (cm, 50 - 250): ", MIN_TINGGI, MAX_TINGGI);
        double laju = bacaRentang("Laju perubahan (kg/minggu, 0.25 - 1): ", MIN_LAJU, MAX_LAJU);

        double tinggiM = tinggi / 100.0;
        double bmi = berat / (tinggiM * tinggiM);
        System.out.printf("%nBMI saat ini: %.2f (%s)%n", bmi, NAMA_KATEGORI[indexKategori(bmi)]);

        if (bmi >= BATAS_KURUS && bmi < BATAS_NORMAL) {
            System.out.println("Berat badan sudah normal. Tidak perlu target perubahan.");
            return;
        }

        boolean naik = bmi < BATAS_KURUS;
        double target = naik ? BATAS_KURUS * tinggiM * tinggiM : BMI_NORMAL_MAKS * tinggiM * tinggiM;
        double selisih = Math.abs(target - berat);
        System.out.printf("Target berat          : %.1f kg (%s %.1f kg)%n",
                target, naik ? "naik" : "turun", selisih);

        System.out.println("\nPerkembangan tiap 4 minggu:");
        double sekarang = berat;
        int minggu = 0;
        while (naik ? sekarang < target : sekarang > target) {
            sekarang = naik ? sekarang + laju : sekarang - laju;
            minggu++;
            if (minggu % 4 == 0) {
                System.out.printf("Minggu %-4d : %.1f kg%n", minggu, sekarang);
            }
        }
        System.out.println("\n--- HASIL ESTIMASI ---");
        System.out.println("Estimasi waktu        : " + minggu + " minggu");
        System.out.printf("Setara                : %.1f bulan%n", minggu / 4.0);
    }

    // ===== Menu 4: Informasi program =====
    static void tampilkanInfo() {
        System.out.println("\n--- INFORMASI PROGRAM ---");
        System.out.println("Rumus BMI = berat (kg) / (tinggi (m) x tinggi (m))");
        System.out.println("Kategori (acuan WHO):");
        System.out.println("  BMI < 18.5          : KURUS");
        System.out.println("  BMI 18.5 - 24.9     : NORMAL");
        System.out.println("  BMI 25.0 - 29.9     : BERLEBIH");
        System.out.println("  BMI >= 30.0         : OBESITAS");
        System.out.println("Hasil BMI hanya gambaran awal, bukan diagnosis medis.");
    }

    // ===== Fungsi pengklasifikasi =====
    static int indexKategori(double bmi) {
        if (bmi < BATAS_KURUS) return 0;
        else if (bmi < BATAS_NORMAL) return 1;
        else if (bmi < BATAS_BERLEBIH) return 2;
        else return 3;
    }

    static String klasifikasiKelompok(double persenNormal) {
        if (persenNormal >= 70) return "BAIK";
        else if (persenNormal >= 40) return "CUKUP";
        else return "PERLU PERHATIAN";
    }

    static String saranKategori(String kategori) {
        if (kategori.equals("KURUS")) return "Tambah asupan gizi seimbang dan olahraga ringan.";
        else if (kategori.equals("NORMAL")) return "Pertahankan pola makan dan olahraga teratur.";
        else if (kategori.equals("BERLEBIH")) return "Kurangi gula dan lemak, perbanyak aktivitas fisik.";
        else return "Atur pola makan dan konsultasikan dengan tenaga kesehatan.";
    }

    // ===== Fungsi validasi input =====
    static String bacaBaris() {
        if (!sc.hasNextLine()) {
            System.out.println("\n[INFO] Input berakhir. Program ditutup.");
            System.exit(0);
        }
        return sc.nextLine().trim();
    }

    static double bacaNonNegatif(String pesan) {
        while (true) {
            System.out.print(pesan);
            String s = bacaBaris().replace(',', '.');
            if (!s.matches("-?\\d+(\\.\\d+)?")) {
                System.out.println("[ERROR] Input harus berupa angka!");
                continue;
            }
            double x = Double.parseDouble(s);
            if (x < 0) {
                System.out.println("[ERROR] Nilai tidak boleh negatif!");
            } else {
                return x;
            }
        }
    }

    static double bacaRentang(String pesan, double min, double max) {
        while (true) {
            double x = bacaNonNegatif(pesan);
            if (x == 0) {
                System.out.println("[ERROR] Nilai tidak boleh nol (pembagian dengan nol)!");
            } else if (x < min || x > max) {
                System.out.printf("[ERROR] Nilai harus antara %s dan %s!%n", fmt(min), fmt(max));
            } else {
                return x;
            }
        }
    }

    static int bacaJumlah(String pesan, int max) {
        while (true) {
            double x = bacaNonNegatif(pesan);
            if (x == 0) {
                System.out.println("[ERROR] Nilai tidak boleh nol (pembagian dengan nol)!");
            } else if (x > max || x != Math.floor(x)) {
                System.out.println("[ERROR] Jumlah harus bilangan bulat antara 1 dan " + max + "!");
            } else {
                return (int) x;
            }
        }
    }

    static String bacaNama(String pesan) {
        while (true) {
            System.out.print(pesan);
            String s = bacaBaris();
            if (s.isEmpty()) {
                System.out.println("[ERROR] Nama tidak boleh kosong!");
            } else {
                return s;
            }
        }
    }

    static String fmt(double x) {
        return (x == Math.floor(x)) ? String.valueOf((long) x) : String.valueOf(x);
    }
}
