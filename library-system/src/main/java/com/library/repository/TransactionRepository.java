package com.library.repository;
import com.library.entity.Transaction;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
  List<Transaction> findByStatus(String status);
  boolean existsByBookId(Long id);
  boolean existsByBorrowerId(Long id);
  long countByBorrowerIdAndStatus(Long borrowerId, String status);
  boolean existsByBorrowerIdAndBookIdAndStatus(Long borrowerId, Long bookId, String status);
}
