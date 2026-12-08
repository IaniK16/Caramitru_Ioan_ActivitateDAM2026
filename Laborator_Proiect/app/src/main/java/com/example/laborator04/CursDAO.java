package com.example.laborator04;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Delete;
import androidx.room.Update;

import java.util.List;

@Dao
public interface CursDAO {

    @Insert
    long insert(CursInformatica curs);

    @Query("SELECT * FROM cursuri")
    List<CursInformatica> getAll();

    @Query("SELECT * FROM cursuri WHERE numeCurs = :nume")
    List<CursInformatica> cautaDupaNume(String nume);

    @Delete
    void delete(CursInformatica curs);

    @Update
    void update(CursInformatica curs);
}