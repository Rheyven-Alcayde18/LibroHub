package com.library.auth;
/** INHERITANCE + POLYMORPHISM: the user (library member) side. Linked to a Borrower record by borrower ID. */
public class UserAccount extends Account {
  private final String borrowerCode;
  public UserAccount(String u, String p, String borrowerCode) { super(u, p); this.borrowerCode = borrowerCode; }
  public String getBorrowerCode() { return borrowerCode; }
  @Override public String role() { return "User"; }
  @Override public String homePath() { return "/user"; }
}
