package com.library.entity;
import jakarta.persistence.*;
/** INHERITANCE + POLYMORPHISM: Faculty rules (more books, longer loan, lower fine). */
@Entity @DiscriminatorValue("FACULTY")
public class FacultyBorrower extends Borrower {
  @Override public String getBorrowerType() { return "Faculty"; }
  @Override public int getMaxBooks() { return 10; }
  @Override public int getLoanDays() { return 30; }
  @Override public double getFinePerDay() { return 2.0; }
}
