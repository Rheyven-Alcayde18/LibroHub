package com.library.auth;
/** ABSTRACTION: abstract login account. Each subclass says its role and which side of the site it belongs to. */
public abstract class Account {
  private final String username, password;           // ENCAPSULATION: private, read-only
  protected Account(String u, String p) { username = u; password = p; }
  public String getUsername() { return username; }
  public boolean passwordMatches(String p) { return password.equals(p); }
  public abstract String role();
  public abstract String homePath();                 // POLYMORPHISM: "/admin" or "/user"
}
