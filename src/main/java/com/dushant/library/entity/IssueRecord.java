package com.dushant.library.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Getter @Setter @NoArgsConstructor
public class IssueRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    private Book book;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    private User user;

    private LocalDate issueDate;
    private LocalDate returnDate; // null until returned
}
