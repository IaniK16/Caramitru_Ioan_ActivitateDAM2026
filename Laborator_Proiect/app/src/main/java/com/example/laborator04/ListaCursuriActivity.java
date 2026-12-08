package com.example.laborator04;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.room.Room;

import java.util.ArrayList;
import java.util.List;

public class ListaCursuriActivity extends AppCompatActivity {

    private static final int REQUEST_MODIFICARE = 200;

    private ArrayList<CursInformatica> listaCursuri;
    private CursAdapter adapter;
    private int pozitieSelectata;
    private BazaDeDate db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_cursuri);

        db = Room.databaseBuilder(
                getApplicationContext(),
                BazaDeDate.class,
                "baza_cursuri"
        ).allowMainThreadQueries().build();

        ListView listView = findViewById(R.id.listViewCursuri);
        EditText etCautare = findViewById(R.id.etCautare);
        Button btnCautare = findViewById(R.id.btnCautare);
        Button btnToate = findViewById(R.id.btnToate);

        listaCursuri = new ArrayList<>();

        adapter = new CursAdapter(
                listaCursuri,
                this,
                R.layout.item_curs
        );

        listView.setAdapter(adapter);

        // Afisam toate cursurile din baza de date
        afiseazaToate();

        // Cautare dupa denumirea cursului
        btnCautare.setOnClickListener(v -> {

            String nume = etCautare.getText().toString().trim();

            if (nume.isEmpty()) {
                Toast.makeText(this,
                        "Introdu denumirea cursului",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            List<CursInformatica> rezultate =
                    db.getCursDAO().cautaDupaNume(nume);

            listaCursuri.clear();
            listaCursuri.addAll(rezultate);
            adapter.notifyDataSetChanged();

            if (rezultate.isEmpty()) {
                Toast.makeText(this,
                        "Nu exista acest curs",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // Revenim la toate cursurile
        btnToate.setOnClickListener(v -> {
            etCautare.setText("");
            afiseazaToate();
        });

        // Click pentru modificarea unui curs
        listView.setOnItemClickListener((parent, view, position, id) -> {

            pozitieSelectata = position;

            Intent intent = new Intent(
                    this,
                    AdaugaCursInformaticaActivity.class
            );

            intent.putExtra("curs", listaCursuri.get(position));
            startActivityForResult(intent, REQUEST_MODIFICARE);
        });

        // Click lung pentru stergerea unui curs
        listView.setOnItemLongClickListener((parent, view, position, id) -> {

            CursInformatica curs = listaCursuri.get(position);

            db.getCursDAO().delete(curs);

            listaCursuri.remove(position);
            adapter.notifyDataSetChanged();

            Toast.makeText(this,
                    "Curs sters din baza de date",
                    Toast.LENGTH_SHORT).show();

            return true;
        });
    }

    private void afiseazaToate() {

        listaCursuri.clear();
        listaCursuri.addAll(db.getCursDAO().getAll());

        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            @Nullable Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_MODIFICARE
                && resultCode == RESULT_OK
                && data != null) {

            CursInformatica curs = data.getParcelableExtra("curs");

            if (curs != null) {
                afiseazaToate();
            }
        }
    }

    public void inapoi(View view) {
        finish();
    }
}