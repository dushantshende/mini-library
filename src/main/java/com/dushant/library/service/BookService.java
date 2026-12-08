package com.dushant.library.service;

import com.dushant.library.entity.Book;
import com.dushant.library.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class BookService {
    private final BookRepository books;

    public List<Book> search(String q) {
        if (q == null || q.isBlank()) return books.findAll();
        return books.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(q, q);
    }

    public Book add(Book b) {
        b.setId(null);
        b.setAvailableCopies(b.getTotalCopies());
        return books.save(b);
    }

    @Transactional
    public Book update(Long id, Book in) {
        Book b = books.findById(id).orElseThrow(() -> new NoSuchElementException("Book not found"));
        int diff = in.getTotalCopies() - b.getTotalCopies();
        b.setTitle(in.getTitle());
        b.setAuthor(in.getAuthor());
        b.setTotalCopies(in.getTotalCopies());
        b.setAvailableCopies(Math.max(0, b.getAvailableCopies() + diff));
        return b;
    }

    public void delete(Long id) {
        if (!books.existsById(id)) throw new NoSuchElementException("Book not found");
        books.deleteById(id);
    }
}
