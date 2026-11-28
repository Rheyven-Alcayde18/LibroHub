package com.library.entity;
import jakarta.persistence.*;
/** ABSTRACTION: Borrower is now abstract. It declares the borrowing RULES (limit, loan days, fine) but each type decides the numbers.
 *  INHERITANCE: StudentBorrower, FacultyBorrower and GuestBorrower extend Borrower, which extends Person -> BaseEntity.
 *  POLYMORPHISM: LibraryService calls borrower.getMaxBooks() / getLoanDays() / getFinePerDay() and each type answers differently. */
@Entity @Table(name = "borrowers")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "borrower_type", discriminatorType = DiscriminatorType.STRING)
public abstract class Borrower extends Person {
  private String borrowerCode;                       // e.g. BR-0001, generated after first save
  public String getBorrowerCode() { return borrowerCode; }
  public void setBorrowerCode(String c) { borrowerCode = c; }

  // ---- ABSTRACT rules: every borrower type MUST define these ----
  public abstract String getBorrowerType();          // "Student", "Faculty", "Guest"
  public abstract int getMaxBooks();                 // how many books at one time
  public abstract int getLoanDays();                 // days until the book is due
  public abstract double getFinePerDay();            // pesos per day late

  /** ENCAPSULATION: the borrow-limit rule lives in one place. */
  public boolean canBorrow(long activeLoans) { return activeLoans < getMaxBooks(); }

  /** Creates the right subclass from the registration form. */
  public static Borrower ofType(String type) {
    if (type == null) throw new IllegalArgumentException("Select a borrower type.");
    switch (type.trim().toLowerCase()) {
      case "student": return new StudentBorrower();
      case "faculty": return new FacultyBorrower();
      case "guest": return new GuestBorrower();
      default: throw new IllegalArgumentException("Unknown borrower type: " + type);
    }
  }

  @Override public String getRole() { return "Borrower"; }
  @Override public String displayDetails() { return borrowerCode + " - " + getFullName() + " (" + getBorrowerType() + ") <" + getEmail() + ">"; }
  /** POLYMORPHISM (overloading) */
  public boolean matches(String q) { String s = q.toLowerCase(); return getFullName().toLowerCase().contains(s) || (borrowerCode != null && borrowerCode.toLowerCase().contains(s)) || getBorrowerType().toLowerCase().contains(s); }
}
