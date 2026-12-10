package com.homeinventory.model;

public class Category {
    private final long id;
    private final String name;
    private final int itemCount;

    public Category(long id, String name) { this(id, name, 0); }
    public Category(long id, String name, int itemCount) {
        this.id = id;
        this.name = name;
        this.itemCount = itemCount;
    }
    public long getId() { return id; }
    public String getName() { return name; }
    public int getItemCount() { return itemCount; }
}
