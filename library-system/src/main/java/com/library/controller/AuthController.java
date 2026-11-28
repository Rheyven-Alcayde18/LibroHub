package com.library.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.library.auth.AuthService;

import jakarta.servlet.http.HttpSession;
@Controller
public class AuthController {
  private final AuthService auth;
  public AuthController(AuthService a) { auth = a; }
  @GetMapping("/login") public String form() { return "login"; }
  @GetMapping("/signup") public String signupForm() { return "signup"; }
  @PostMapping("/signup")
  public String signup(@RequestParam String username, @RequestParam String password, @RequestParam String confirm, @RequestParam String type,
                       @RequestParam String fullName, @RequestParam String email, @RequestParam String contactNumber, @RequestParam String address, RedirectAttributes ra) {
    try {
      auth.register(username, password, confirm, type, fullName, email, contactNumber, address);
      ra.addFlashAttribute("msg", "Account created! You can log in now.");
      return "redirect:/login";
    } catch (RuntimeException e) { ra.addFlashAttribute("err", e.getMessage()); return "redirect:/signup"; }
  }
  @PostMapping("/login")
  public String login(@RequestParam String username, @RequestParam String password, HttpSession s, RedirectAttributes ra) {
    var a = auth.authenticate(username.trim(), password);
    if (a.isEmpty()) { ra.addFlashAttribute("err", "Wrong username or password."); return "redirect:/login"; }
    s.setAttribute("account", a.get());
    return "redirect:/";
  }
  @PostMapping("/logout") public String logout(HttpSession s) { s.invalidate(); return "redirect:/login"; }
}