package com.library.dao.file;

import com.library.dao.BookDao;
import com.library.model.Book;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class FileBookDao implements BookDao {
    private final Path filePath;

    // CSV header: id,isbn,title,author,year,copies_total,copies_available
    public FileBookDao(String file) {
        this.filePath = Paths.get(file);
        ensureFileExists();
    }

    private void ensureFileExists() {
        try {
            if (Files.notExists(filePath.getParent())) {
                Files.createDirectories(filePath.getParent());
            }
            if (Files.notExists(filePath)) {
                Files.write(filePath, Arrays.asList("id,isbn,title,author,year,copies_total,copies_available"));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public synchronized Book save(Book book) throws Exception {
        List<Book> books = findAll();
        if (book.getId() <= 0) {
            int maxId = books.stream().mapToInt(Book::getId).max().orElse(0);
            book.setId(maxId + 1);
            books.add(book);
        } else {
            boolean updated = false;
            for (int i = 0; i < books.size(); i++) {
                if (books.get(i).getId() == book.getId()) {
                    books.set(i, book);
                    updated = true;
                    break;
                }
            }
            if (!updated) {
                books.add(book);
            }
        }
        writeAll(books);
        return book;
    }

    @Override
    public synchronized Optional<Book> findById(int id) throws Exception {
        return findAll().stream().filter(b -> b.getId() == id).findFirst();
    }

    @Override
    public synchronized Optional<Book> findByIsbn(String isbn) throws Exception {
        return findAll().stream().filter(b -> isbn != null && isbn.equals(b.getIsbn())).findFirst();
    }

    @Override
    public synchronized List<Book> findAll() throws Exception {
        if (Files.notExists(filePath)) return new ArrayList<>();
        List<String> lines = Files.readAllLines(filePath);
        List<Book> list = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) { // skip header
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;
            // naive CSV parse (assumes no commas inside fields)
            String[] p = line.split(",", -1);
            if (p.length < 7) continue;
            try {
                int id = Integer.parseInt(p[0]);
                String isbn = p[1];
                String title = p[2];
                String author = p[3];
                int year = Integer.parseInt(p[4]);
                int total = Integer.parseInt(p[5]);
                int avail = Integer.parseInt(p[6]);
                Book b = new Book(id, isbn, title, author, year, total, avail);
                list.add(b);
            } catch (NumberFormatException ex) {
                // skip malformed line
            }
        }
        return list;
    }

    @Override
    public synchronized boolean delete(int id) throws Exception {
        List<Book> books = findAll();
        boolean removed = books.removeIf(b -> b.getId() == id);
        if (removed) writeAll(books);
        return removed;
    }

    private void writeAll(List<Book> books) throws IOException {
        List<String> out = new ArrayList<>();
        out.add("id,isbn,title,author,year,copies_total,copies_available");
        out.addAll(books.stream().map(b ->
                String.format("%d,%s,%s,%s,%d,%d,%d",
                        b.getId(),
                        nullToEmpty(b.getIsbn()),
                        nullToEmpty(b.getTitle()),
                        nullToEmpty(b.getAuthor()),
                        b.getYear(),
                        b.getCopiesTotal(),
                        b.getCopiesAvailable()
                )
        ).collect(Collectors.toList()));
        Files.write(filePath, out, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    private String nullToEmpty(String s) {
        return s == null ? "" : s.replace(",", " "); // naive: remove commas to keep CSV integrity
    }
}
