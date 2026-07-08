package com.example.projectapps.favorite;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import java.util.List;

@Dao
public interface UmkmDao {
    @Query("SELECT * FROM umkm_table ORDER BY id DESC")
    List<UmkmEntity> getAllUmkm();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUmkm(UmkmEntity umkm);

    @Query("DELETE FROM umkm_table WHERE id = :umkmId")
    void deleteUmkmById(int umkmId);
}
