package com.library.repository;
import com.library.entity.Borrower;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface BorrowerRepository extends JpaRepository<Borrower, Long> { Optional<Borrower> findByEmailIgnoreCase(String email);
  Optional<Borrower> findByBorrowerCode(String code); }
