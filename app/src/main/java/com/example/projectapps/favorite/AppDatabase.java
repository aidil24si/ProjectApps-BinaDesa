package com.example.projectapps.favorite;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {FavoriteProduct.class, UmkmEntity.class, ForumMessageEntity.class}, version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public abstract FavoriteProductDao favoriteProductDao();
    public abstract UmkmDao umkmDao();
    public abstract ForumMessageDao forumMessageDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                        context.getApplicationContext(),
                        AppDatabase.class,
                        "bina_desa_database"
                    )
                    .fallbackToDestructiveMigration() // Reset db otomatis saat skema naik versi
                    .allowMainThreadQueries() // Diperbolehkan untuk contoh praktikum
                    .build();
                }
            }
        }
        return INSTANCE;
    }
}
