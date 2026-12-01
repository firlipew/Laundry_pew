package com.arjuna.kalkulatorrevan;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.math.BigDecimal;

public class MainActivity extends AppCompatActivity {

    TextView layar;

    String angkaSekarang = "0";
    String operator = "";
    double angkaPertama = 0;
    boolean angkaBaru = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        layar = findViewById(R.id.layar);

        // Tombol angka
        int[] angkaId = {
                R.id.btn0, R.id.btn1, R.id.btn2,
                R.id.btn3, R.id.btn4, R.id.btn5,
                R.id.btn6, R.id.btn7, R.id.btn8,
                R.id.btn9
        };

        for (int i = 0; i < angkaId.length; i++) {
            final String angka = String.valueOf(i);

            Button tombol = findViewById(angkaId[i]);

            tombol.setOnClickListener(v -> masukkanAngka(angka));
        }

        // Tombol operasi
        findViewById(R.id.btnTambah).setOnClickListener(v -> pilihOperator("+"));
        findViewById(R.id.btnKurang).setOnClickListener(v -> pilihOperator("-"));
        findViewById(R.id.btnKali).setOnClickListener(v -> pilihOperator("*"));
        findViewById(R.id.btnBagi).setOnClickListener(v -> pilihOperator("/"));

        // Tombol lainnya
        findViewById(R.id.btnAC).setOnClickListener(v -> hapusSemua());

        findViewById(R.id.btnHasil).setOnClickListener(v -> hitung());

        findViewById(R.id.btnTitik).setOnClickListener(v -> masukkanTitik());

        findViewById(R.id.btnHapus).setOnClickListener(v -> hapusSatu());

        findViewById(R.id.btnPlusMinus).setOnClickListener(v -> ubahTanda());

        findViewById(R.id.btnPersen).setOnClickListener(v -> persen());
    }

    // Memasukkan angka
    void masukkanAngka(String angka) {

        if (angkaBaru) {
            angkaSekarang = angka;
            angkaBaru = false;
        } else {
            if (angkaSekarang.equals("0")) {
                angkaSekarang = angka;
            } else {
                angkaSekarang += angka;
            }
        }

        layar.setText(angkaSekarang);
    }

    // Memasukkan titik desimal
    void masukkanTitik() {

        if (angkaBaru) {
            angkaSekarang = "0.";
            angkaBaru = false;
        } else if (!angkaSekarang.contains(".")) {
            angkaSekarang += ".";
        }

        layar.setText(angkaSekarang);
    }

    // Memilih operator
    void pilihOperator(String op) {

        angkaPertama = Double.parseDouble(angkaSekarang);
        operator = op;
        angkaBaru = true;
    }

    // Menghitung hasil
    void hitung() {

        if (operator.isEmpty()) return;

        double angkaKedua = Double.parseDouble(angkaSekarang);
        double hasil = 0;

        switch (operator) {

            case "+":
                hasil = angkaPertama + angkaKedua;
                break;

            case "-":
                hasil = angkaPertama - angkaKedua;
                break;

            case "*":
                hasil = angkaPertama * angkaKedua;
                break;

            case "/":
                if (angkaKedua == 0) {
                    layar.setText("Tidak bisa dibagi 0");
                    hapusSemua();
                    return;
                }
                hasil = angkaPertama / angkaKedua;
                break;
        }

        angkaSekarang = formatAngka(hasil);
        layar.setText(angkaSekarang);

        operator = "";
        angkaBaru = true;
    }

    // Format hasil agar tidak menampilkan .0
    String formatAngka(double angka) {
        return BigDecimal.valueOf(angka)
                .stripTrailingZeros()
                .toPlainString();
    }

    // Menghapus semua
    void hapusSemua() {

        angkaSekarang = "0";
        angkaPertama = 0;
        operator = "";
        angkaBaru = true;

        layar.setText("0");
    }

    // Menghapus satu angka
    void hapusSatu() {

        if (angkaBaru) return;

        if (angkaSekarang.length() > 1) {
            angkaSekarang = angkaSekarang.substring(
                    0, angkaSekarang.length() - 1
            );
        } else {
            angkaSekarang = "0";
            angkaBaru = true;
        }

        layar.setText(angkaSekarang);
    }

    // Mengubah positif dan negatif
    void ubahTanda() {

        if (angkaSekarang.equals("0")) return;

        if (angkaSekarang.startsWith("-")) {
            angkaSekarang = angkaSekarang.substring(1);
        } else {
            angkaSekarang = "-" + angkaSekarang;
        }

        layar.setText(angkaSekarang);
    }

    // Persen
    void persen() {

        double nilai = Double.parseDouble(angkaSekarang);

        angkaSekarang = formatAngka(nilai / 100);

        layar.setText(angkaSekarang);
        angkaBaru = true;
    }
}