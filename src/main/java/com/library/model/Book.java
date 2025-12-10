package com.library.model;

public class Book {
    private int id;
    private String isbn;
    private String title;
    private String author;
    private int year;
    private int copiesTotal;
    private int copiesAvailable;

    public Book() {}

    public Book(int id, String isbn, String title, String author, int year, int copiesTotal, int copiesAvailable) {
        this.id = id; this.isbn = isbn; this.title = title;
        this.author = author; this.year = year;
        this.copiesTotal = copiesTotal; this.copiesAvailable = copiesAvailable;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public int getCopiesTotal() { return copiesTotal; }
    public void setCopiesTotal(int copiesTotal) { this.copiesTotal = copiesTotal; }

    public int getCopiesAvailable() { return copiesAvailable; }
    public void setCopiesAvailable(int copiesAvailable) { this.copiesAvailable = copiesAvailable; }

    @Override
    public String toString() {
        return id + " | " + isbn + " | " + title + " | " + author + " | " + copiesAvailable + "/" + copiesTotal;
    }
}
