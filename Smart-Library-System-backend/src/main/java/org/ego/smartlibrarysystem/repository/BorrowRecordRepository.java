package org.ego.smartlibrarysystem.repository;

import org.ego.smartlibrarysystem.model.BorrowRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {
    List<BorrowRecord> findByUserId(Long userId);
    boolean existsByBookIdAndStatus(Long bookId, String status);
}
