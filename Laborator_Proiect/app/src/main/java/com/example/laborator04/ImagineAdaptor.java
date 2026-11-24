package com.example.laborator04;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

public class ImagineAdaptor extends BaseAdapter {

    private Context context;
    private int resursaLayout;
    private List<ImagineDomeniu> lista;

    public ImagineAdaptor(Context context, int resursaLayout,
                          List<ImagineDomeniu> lista) {
        this.context = context;
        this.resursaLayout = resursaLayout;
        this.lista = lista;
    }

    @Override
    public int getCount() {
        return lista.size();
    }

    @Override
    public Object getItem(int position) {
        return lista.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        View v = LayoutInflater.from(context)
                .inflate(resursaLayout, parent, false);

        ImageView imagineIV = v.findViewById(R.id.imagineIV);
        TextView descriereTV = v.findViewById(R.id.descriereTV);

        ImagineDomeniu imagine = lista.get(position);

        imagineIV.setImageBitmap(imagine.getImagine());
        descriereTV.setText(imagine.getTextAfisat());

        return v;
    }
}
