package com.library.entity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
/** A login created through "Sign up". Linked to a Borrower by borrower code. */
@Entity @Table(name = "user_logins")
public class UserLogin {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @Column(unique = true, nullable = false) private String username;
  @Column(nullable = false) private String password;
  @Column(nullable = false) private String borrowerCode;
  protected UserLogin() {}
  public UserLogin(String username, String password, String borrowerCode) { this.username = username; this.password = password; this.borrowerCode = borrowerCode; }
  public String getUsername() { return username; }
  public String getPassword() { return password; }
  public String getBorrowerCode() { return borrowerCode; }
}