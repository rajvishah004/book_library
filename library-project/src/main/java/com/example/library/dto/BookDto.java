package com.example.library.dto;

import java.util.UUID;

public class BookDto {
    public UUID id;
    public String title;
    public String author;
    public String category;
    public boolean isAvailable;
    public int totalCopies;
    public int availableCopies;
}
