package com.library.entity;
import jakarta.persistence.*;
/** ABSTRACTION + INHERITANCE: abstract Person; Borrower extends it. Setters validate (ENCAPSULATION). */
@MappedSuperclass
public abstract class Person extends BaseEntity {
  private String fullName, email, contactNumber, address;
  public String getFullName() { return fullName; }
  public void setFullName(String v) { if (v == null || v.isBlank()) throw new IllegalArgumentException("Full name is required."); fullName = v.trim(); }
  public String getEmail() { return email; }
  public void setEmail(String v) { if (v == null || !v.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) throw new IllegalArgumentException("Enter a valid email address."); email = v.trim(); }
  public String getContactNumber() { return contactNumber; }
  public void setContactNumber(String v) { if (v == null || !v.matches("^[0-9+\\- ]{7,15}$")) throw new IllegalArgumentException("Enter a valid contact number (7-15 digits)."); contactNumber = v.trim(); }
  public String getAddress() { return address; }
  public void setAddress(String v) { if (v == null || v.isBlank()) throw new IllegalArgumentException("Address is required."); address = v.trim(); }
  public abstract String getRole();
}
