package com.library.entity;
import jakarta.persistence.*;
/** INHERITANCE + POLYMORPHISM: Student rules. */
@Entity @DiscriminatorValue("STUDENT")
public class StudentBorrower extends Borrower {
  @Override public String getBorrowerType() { return "Student"; }
  @Override public int getMaxBooks() { return 3; }
  @Override public int getLoanDays() { return 7; }
  @Override public double getFinePerDay() { return 5.0; }
}
