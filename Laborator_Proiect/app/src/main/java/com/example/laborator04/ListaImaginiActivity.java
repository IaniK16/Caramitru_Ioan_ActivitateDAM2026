
package com.example.laborator04;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ListaImaginiActivity extends AppCompatActivity {

    private ListView listViewImagini;
    private ArrayList<ImagineDomeniu> listaImagini;
    private ImagineAdaptor adapter;

    private final String[] urlImagini = {
            "https://assets.bytebytego.com/diagrams/0051-10-good-coding-principles.png",
            "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcR_kB4lTl6nkvmRqDeCzQObq8lGysucRxet-hEgY3xFcbsjoKwG-tNYM1g&s=10",
            "https://cdn.mos.cms.futurecdn.net/VFLt5vHV7aCoLrLGjP9Qwm-1920-80.jpg",
            "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQReiFz-kKG5UfRyx-3XD53wk3dqOrRVw7Kvi-sJRs_rg&s=10",
            "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQCJ2rX_bqwOXVZqBeL3Dm2xWwAWPNHb_p3lTb_F5qSvg&s=10"
    };

    private final String[] descrieri = {
            "Principii de programare",
            "Programare si algoritmi",
            "Tehnologii informatice",
            "Dezvoltare software",
            "Informatica si calculatoare"
    };

    private final String[] linkuri = {
            "https://en.wikipedia.org/wiki/Computer_programming",
            "https://en.wikipedia.org/wiki/Algorithm",
            "https://en.wikipedia.org/wiki/Information_technology",
            "https://en.wikipedia.org/wiki/Software_development",
            "https://en.wikipedia.org/wiki/Computer_science"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_imagini);

        listViewImagini = findViewById(R.id.listViewImagini);
        listaImagini = new ArrayList<>();

        adapter = new ImagineAdaptor(
                this,
                R.layout.item_imagine,
                listaImagini
        );

        listViewImagini.setAdapter(adapter);

        listViewImagini.setOnItemClickListener((parent, view, position, id) -> {

            ImagineDomeniu imagine = listaImagini.get(position);

            Intent intent = new Intent(this, WebViewActivity.class);
            intent.putExtra("link", imagine.getLink());
            startActivity(intent);

        });

        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {

            ArrayList<ImagineDomeniu> imaginiDescarcate = new ArrayList<>();

            for (int i = 0; i < urlImagini.length; i++) {

                Bitmap bitmap = descarcaImagine(urlImagini[i]);

                android.util.Log.d(
                        "IMAGINI",
                        "Imagine " + i + ": " +
                                (bitmap == null ? "NULL" : "DESCARCATA")
                );

                imaginiDescarcate.add(
                        new ImagineDomeniu(
                                descrieri[i],
                                bitmap,
                                linkuri[i]
                        )
                );
            }

            handler.post(() -> {

                listaImagini.addAll(imaginiDescarcate);
                adapter.notifyDataSetChanged();

                Toast.makeText(
                        this,
                        "Numar imagini: " + listaImagini.size(),
                        Toast.LENGTH_SHORT
                ).show();

            });

            executor.shutdown();
        });
    }

    private Bitmap descarcaImagine(String adresa) {

        HttpURLConnection conexiune = null;

        try {

            URL url = new URL(adresa);
            conexiune = (HttpURLConnection) url.openConnection();

            conexiune.setConnectTimeout(10000);
            conexiune.setReadTimeout(10000);
            conexiune.connect();

            try (InputStream input = conexiune.getInputStream()) {
                return BitmapFactory.decodeStream(input);
            }

        } catch (Exception e) {

            android.util.Log.e(
                    "IMAGINI",
                    "Eroare descarcare: " + adresa,
                    e
            );

            return null;

        } finally {

            if (conexiune != null) {
                conexiune.disconnect();
            }
        }
    }
}
