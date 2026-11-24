
package com.example.laborator09;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CautareOrasActivity extends AppCompatActivity {

    private EditText etOras;
    private TextView tvRezultat;
    private Button btnCauta;
    private Spinner spinnerZile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cautare_oras);

        etOras = findViewById(R.id.etOras);
        tvRezultat = findViewById(R.id.tvRezultat);
        btnCauta = findViewById(R.id.btnCauta);
        spinnerZile = findViewById(R.id.spinnerZile);

        String[] zile = {"1 zi", "5 zile"};

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                zile
        ) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView text = (TextView) super.getView(position, convertView, parent);
                text.setTextColor(android.graphics.Color.WHITE);
                return text;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                TextView text = (TextView) super.getDropDownView(position, convertView, parent);
                text.setTextColor(android.graphics.Color.BLACK);
                return text;
            }
        };

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerZile.setAdapter(adapter);

        btnCauta.setOnClickListener(v -> {
            String oras = etOras.getText().toString().trim();

            if (oras.isEmpty()) {
                etOras.setError("Introdu un oras");
                return;
            }

            cautaOras(oras);
        });
    }

    private void cautaOras(String oras) {

        String perioada = spinnerZile.getSelectedItem().toString();

        tvRezultat.setText("Se cauta orasul...");
        btnCauta.setEnabled(false);

        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            String rezultat;

            try {
                String adresa =
                        "https://dataservice.accuweather.com/locations/v1/cities/search"
                                + "?apikey=" + URLEncoder.encode(
                                BuildConfig.ACCUWEATHER_API_KEY, "UTF-8")
                                + "&q=" + URLEncoder.encode(oras, "UTF-8");

                String raspuns = citesteAPI(adresa);
                JSONArray array = new JSONArray(raspuns);

                if (array.length() > 0) {
                    JSONObject obiect = array.getJSONObject(0);

                    String cod = obiect.getString("Key");
                    String nume = obiect.getString("LocalizedName");
                    String tara = obiect.getJSONObject("Country")
                            .getString("LocalizedName");

                    String metoda = perioada.equals("1 zi")
                            ? "1day" : "5day";

                    String adresaVreme =
                            "https://dataservice.accuweather.com/forecasts/v1/daily/"
                                    + metoda + "/" + cod
                                    + "?apikey=" + URLEncoder.encode(
                                    BuildConfig.ACCUWEATHER_API_KEY, "UTF-8")
                                    + "&metric=true";

                    String raspunsVreme = citesteAPI(adresaVreme);

                    JSONObject jsonVreme = new JSONObject(raspunsVreme);
                    JSONArray prognoze = jsonVreme.getJSONArray("DailyForecasts");

                    StringBuilder rezultatBuilder = new StringBuilder();

                    rezultatBuilder.append("Oras: ").append(nume)
                            .append("\nTara: ").append(tara)
                            .append("\nCod oras: ").append(cod);

                    for (int i = 0; i < prognoze.length(); i++) {

                        JSONObject prognoza = prognoze.getJSONObject(i);

                        JSONObject temperatura =
                                prognoza.getJSONObject("Temperature");

                        double minima = temperatura
                                .getJSONObject("Minimum")
                                .getDouble("Value");

                        double maxima = temperatura
                                .getJSONObject("Maximum")
                                .getDouble("Value");

                        String data = prognoza.getString("Date");

                        if (data.length() >= 10) {
                            data = data.substring(0, 10);
                        }

                        rezultatBuilder.append("\n\nZiua ")
                                .append(i + 1)
                                .append(" - ")
                                .append(data)
                                .append("\nTemperatura minima: ")
                                .append(minima)
                                .append(" °C")
                                .append("\nTemperatura maxima: ")
                                .append(maxima)
                                .append(" °C");
                    }

                    rezultat = rezultatBuilder.toString();

                } else {
                    rezultat = "Orasul nu a fost gasit";
                }

            } catch (Exception e) {
                rezultat = "Eroare: " + e.getMessage();
            }

            String rezultatFinal = rezultat;

            handler.post(() -> {
                tvRezultat.setText(rezultatFinal);
                btnCauta.setEnabled(true);
            });

            executor.shutdown();
        });
    }

    private String citesteAPI(String adresa) throws Exception {

        HttpURLConnection conexiune = null;

        try {
            URL url = new URL(adresa);
            conexiune = (HttpURLConnection) url.openConnection();

            conexiune.setRequestMethod("GET");
            conexiune.setConnectTimeout(10000);
            conexiune.setReadTimeout(10000);

            int status = conexiune.getResponseCode();

            if (status != 200) {
                throw new Exception("HTTP " + status);
            }

            StringBuilder raspuns = new StringBuilder();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conexiune.getInputStream()))) {

                String linie;

                while ((linie = reader.readLine()) != null) {
                    raspuns.append(linie);
                }
            }

            return raspuns.toString();

        } finally {
            if (conexiune != null) {
                conexiune.disconnect();
            }
        }
    }
}
