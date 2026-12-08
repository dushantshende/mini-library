package com.dushant.library.repository;

import com.dushant.library.entity.IssueRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IssueRecordRepository extends JpaRepository<IssueRecord, Long> {
    List<IssueRecord> findByUserUsernameOrderByIdDesc(String username);
    boolean existsByBookIdAndUserUsernameAndReturnDateIsNull(Long bookId, String username);
}
