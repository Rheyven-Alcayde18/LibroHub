package com.library.service;
import com.library.entity.*;
import com.library.repository.*;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
/** Borrow and return run inside one database transaction: the copy count and the record change together or not at all. */
@Service
public class LibraryService {
  private final BookRepository books; private final BorrowerRepository borrowers; private final TransactionRepository txs;
  public LibraryService(BookRepository b, BorrowerRepository r, TransactionRepository t) { books = b; borrowers = r; txs = t; }
  /** The due date and the borrow limit come from the borrower's TYPE (polymorphism), not from the caller. */
  @Transactional
  public Transaction borrow(Long borrowerId, Long bookId, LocalDate borrowed) {
    Borrower who = borrowers.findById(borrowerId).orElseThrow(() -> new IllegalArgumentException("Select a registered borrower."));
    Book book = books.findById(bookId).orElseThrow(() -> new IllegalArgumentException("Select a book."));
    if (borrowed == null) borrowed = LocalDate.now();
    if (book.getAvailableCopies() < 1) throw new IllegalStateException("No copies of this book are available.");
    if (txs.existsByBorrowerIdAndBookIdAndStatus(borrowerId, bookId, "ACTIVE")) throw new IllegalStateException("This borrower already has this book.");
    long active = txs.countByBorrowerIdAndStatus(borrowerId, "ACTIVE");
    if (!who.canBorrow(active)) throw new IllegalStateException(who.getBorrowerType() + " borrowers can only borrow " + who.getMaxBooks() + " book(s) at a time.");
    Transaction t = new Transaction();
    t.setBook(book); t.setBorrower(who); t.setDates(borrowed, borrowed.plusDays(who.getLoanDays()));
    book.setAvailableCopies(book.getAvailableCopies() - 1);
    return txs.save(t);
  }
  @Transactional
  public Transaction returnBook(Long txId) {
    Transaction t = txs.findById(txId).orElseThrow(() -> new IllegalArgumentException("Transaction not found."));
    t.markReturned();
    Book b = t.getBook();
    b.setAvailableCopies(b.getAvailableCopies() + 1);
    return t;
  }
}
