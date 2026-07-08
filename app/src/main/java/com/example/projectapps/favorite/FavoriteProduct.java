package com.example.projectapps.favorite;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "favorite_products")
public class FavoriteProduct {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String name;
    private String imageUrl;

    public FavoriteProduct(String name, String imageUrl) {
        this.name = name;
        this.imageUrl = imageUrl;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
