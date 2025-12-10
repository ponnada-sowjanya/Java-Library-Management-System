package com.library.dao;

import com.library.model.Book;
import java.util.List;
import java.util.Optional;

public interface BookDao {

    Book save(Book book) throws Exception;

    Optional<Book> findById(int id) throws Exception;

    Optional<Book> findByIsbn(String isbn) throws Exception;

    List<Book> findAll() throws Exception;

    boolean delete(int id) throws Exception;
}
