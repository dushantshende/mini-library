package com.dushant.library.service;

import com.dushant.library.entity.Book;
import com.dushant.library.entity.IssueRecord;
import com.dushant.library.entity.User;
import com.dushant.library.repository.BookRepository;
import com.dushant.library.repository.IssueRecordRepository;
import com.dushant.library.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class IssueService {
    private final IssueRecordRepository issues;
    private final BookRepository books;
    private final UserRepository users;

    @Transactional
    public IssueRecord issue(Long bookId, String username) {
        Book book = books.findById(bookId).orElseThrow(() -> new NoSuchElementException("Book not found"));
        if (issues.existsByBookIdAndUserUsernameAndReturnDateIsNull(bookId, username)) {
            throw new IllegalStateException("You already have this book");
        }
        if (book.getAvailableCopies() < 1) throw new IllegalStateException("No copies available");
        User user = users.findByUsername(username).orElseThrow();
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        IssueRecord r = new IssueRecord();
        r.setBook(book);
        r.setUser(user);
        r.setIssueDate(LocalDate.now());
        return issues.save(r);
    }

    @Transactional
    public IssueRecord returnBook(Long recordId, String username) {
        IssueRecord r = issues.findById(recordId).orElseThrow(() -> new NoSuchElementException("Record not found"));
        if (!r.getUser().getUsername().equals(username)) throw new IllegalStateException("Not your record");
        if (r.getReturnDate() != null) throw new IllegalStateException("Already returned");
        r.setReturnDate(LocalDate.now());
        Book b = r.getBook();
        b.setAvailableCopies(b.getAvailableCopies() + 1);
        return r;
    }

    public List<IssueRecord> myIssues(String username) {
        return issues.findByUserUsernameOrderByIdDesc(username);
    }
}
