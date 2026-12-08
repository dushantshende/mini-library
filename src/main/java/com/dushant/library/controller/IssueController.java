package com.dushant.library.controller;

import com.dushant.library.entity.IssueRecord;
import com.dushant.library.service.IssueService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/issues")
@RequiredArgsConstructor
public class IssueController {
    private final IssueService service;

    @PostMapping("/{bookId}")
    public IssueRecord issue(@PathVariable Long bookId, Authentication auth) {
        return service.issue(bookId, auth.getName());
    }

    @PostMapping("/{recordId}/return")
    public IssueRecord returnBook(@PathVariable Long recordId, Authentication auth) {
        return service.returnBook(recordId, auth.getName());
    }

    @GetMapping("/my")
    public List<IssueRecord> mine(Authentication auth) {
        return service.myIssues(auth.getName());
    }
}
