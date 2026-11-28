package com.library.entity;
import jakarta.persistence.*;
/** INHERITANCE + POLYMORPHISM: Guest rules (strictest). */
@Entity @DiscriminatorValue("GUEST")
public class GuestBorrower extends Borrower {
  @Override public String getBorrowerType() { return "Guest"; }
  @Override public int getMaxBooks() { return 1; }
  @Override public int getLoanDays() { return 3; }
  @Override public double getFinePerDay() { return 10.0; }
}
