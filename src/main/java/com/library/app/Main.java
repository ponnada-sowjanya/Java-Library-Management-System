package com.library.app;

import com.library.dao.BookDao;
import com.library.dao.file.FileBookDao;
import com.library.model.Book;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        BookDao dao = new FileBookDao("data/books.csv");

        Book b1 = new Book(0, "978-1", "Learn Java", "You", 2025, 3, 3);
        dao.save(b1);

        Book b2 = new Book(0, "978-2", "Advanced Java", "Someone", 2023, 2, 2);
        dao.save(b2);

        List<Book> all = dao.findAll();
        System.out.println("Books in file:");
        for (Book bk : all) {
            System.out.println(bk);
        }

        dao.findByIsbn("978-1").ifPresent(book -> System.out.println("Found by ISBN: " + book));
    }
}
