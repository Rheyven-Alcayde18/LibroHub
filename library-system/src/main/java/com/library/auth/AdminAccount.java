package com.library.auth;
/** INHERITANCE + POLYMORPHISM: the admin side of the site. */
public class AdminAccount extends Account {
  public AdminAccount(String u, String p) { super(u, p); }
  @Override public String role() { return "Admin"; }
  @Override public String homePath() { return "/admin"; }
}
