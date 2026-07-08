package com.example.projectapps.favorite;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "umkm_table")
public class UmkmEntity {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String name;
    private String owner;
    private String category;
    private String phone;
    private String address;
    private String description;
    private String imagePath; // Path ke file foto produk di memori privat HP

    public UmkmEntity(String name, String owner, String category, String phone, String address, String description, String imagePath) {
        this.name = name;
        this.owner = owner;
        this.category = category;
        this.phone = phone;
        this.address = address;
        this.description = description;
        this.imagePath = imagePath;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}
