package com.library.entity;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
/** INHERITANCE + POLYMORPHISM: third BaseEntity child with its own displayDetails().
 *  ENCAPSULATION: the fine is private and has NO setter; it is only computed inside this class. */
@Entity @Table(name = "transactions")
public class Transaction extends BaseEntity {
  @ManyToOne(optional = false) private Book book;
  @ManyToOne(optional = false) private Borrower borrower;
  private LocalDate borrowDate, expectedReturnDate, actualReturnDate;
  private String status = "ACTIVE";
  private double fine;                                   // final fine, saved when the book is returned
  public Book getBook() { return book; }           public void setBook(Book b) { book = b; }
  public Borrower getBorrower() { return borrower; } public void setBorrower(Borrower b) { borrower = b; }
  public LocalDate getBorrowDate() { return borrowDate; }
  public LocalDate getExpectedReturnDate() { return expectedReturnDate; }
  public LocalDate getActualReturnDate() { return actualReturnDate; }
  public String getStatus() { return status; }
  public double getFine() { return fine; }
  public void setDates(LocalDate borrowed, LocalDate due) {   // ENCAPSULATION: validated change
    if (borrowed == null || due == null) throw new IllegalArgumentException("Both dates are required.");
    if (due.isBefore(borrowed)) throw new IllegalArgumentException("Return date cannot be before the borrowing date.");
    borrowDate = borrowed; expectedReturnDate = due;
  }
  public void markReturned() {
    if (!"ACTIVE".equals(status)) throw new IllegalStateException("This book was already returned.");
    status = "RETURNED"; actualReturnDate = LocalDate.now();
    fine = computeFine(actualReturnDate);                 // lock in the fine at return time
  }
  public boolean isOverdue() { return "ACTIVE".equals(status) && expectedReturnDate.isBefore(LocalDate.now()); }
  public String getDisplayStatus() { return "RETURNED".equals(status) ? "Returned" : isOverdue() ? "Overdue" : "Borrowed"; }

  /** Days late: counted to the return date if returned, otherwise to today. */
  public long getDaysLate() {
    LocalDate end = actualReturnDate != null ? actualReturnDate : LocalDate.now();
    return Math.max(0, ChronoUnit.DAYS.between(expectedReturnDate, end));
  }
  /** POLYMORPHISM: the rate comes from the borrower's own type (Student 5, Faculty 2, Guest 10 per day). */
  public double computeFine(LocalDate asOf) {
    long late = Math.max(0, ChronoUnit.DAYS.between(expectedReturnDate, asOf));
    return late * borrower.getFinePerDay();
  }
  /** Saved fine if returned; otherwise the fine growing as of today. */
  public double getCurrentFine() { return "RETURNED".equals(status) ? fine : computeFine(LocalDate.now()); }

  @Override public String displayDetails() { return book.getTitle() + " -> " + borrower.getFullName() + " [" + getDisplayStatus() + "]"; }
}
