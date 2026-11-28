package com.library.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.library.auth.Account;

import jakarta.servlet.http.HttpSession;
/** Sends each account to its own side of the site. */
@Controller
public class HomeController {
  @GetMapping("/") public String home(HttpSession s) { return "redirect:" + ((Account) s.getAttribute("account")).homePath(); }
}
