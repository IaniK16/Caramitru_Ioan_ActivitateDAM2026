package com.example.laborator04;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = {CursInformatica.class},
        version = 1, exportSchema = false)
public abstract class BazaDeDate extends RoomDatabase {

    public abstract CursDAO getCursDAO();

}