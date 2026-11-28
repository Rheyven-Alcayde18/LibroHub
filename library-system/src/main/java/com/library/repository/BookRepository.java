package com.library.repository;
import com.library.entity.Book;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface BookRepository extends JpaRepository<Book, Long> { Optional<Book> findByIsbn(String isbn); }
