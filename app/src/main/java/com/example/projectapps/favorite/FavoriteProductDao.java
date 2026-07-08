package com.example.projectapps.favorite;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import java.util.List;

@Dao
public interface FavoriteProductDao {
    @Query("SELECT * FROM favorite_products")
    List<FavoriteProduct> getAllFavorites();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertFavorite(FavoriteProduct product);

    @Query("DELETE FROM favorite_products WHERE name = :productName")
    void deleteFavoriteByName(String productName);

    @Query("SELECT EXISTS(SELECT * FROM favorite_products WHERE name = :productName)")
    boolean isFavorite(String productName);
}
