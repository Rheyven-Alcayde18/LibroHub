package com.library.controller.admin;
import com.library.entity.*;
import com.library.repository.*;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class AdminDashboardController {
  private final BookRepository books; private final BorrowerRepository borrowers; private final TransactionRepository txs;
  public AdminDashboardController(BookRepository b, BorrowerRepository r, TransactionRepository t) { books = b; borrowers = r; txs = t; }
  @GetMapping("/admin")
  public String home(Model m) {
    var all = txs.findAll(); var bl = books.findAll();
    m.addAttribute("totalBooks", bl.stream().mapToInt(Book::getTotalCopies).sum());
    m.addAttribute("availableBooks", bl.stream().mapToInt(Book::getAvailableCopies).sum());
    m.addAttribute("borrowedBooks", all.stream().filter(t -> "ACTIVE".equals(t.getStatus())).count());
    m.addAttribute("overdue", all.stream().filter(Transaction::isOverdue).count());
    m.addAttribute("finesDue", all.stream().filter(Transaction::isOverdue).mapToDouble(Transaction::getCurrentFine).sum());
    m.addAttribute("borrowerCount", borrowers.count());
    m.addAttribute("recent", all.stream().sorted(Comparator.comparing(Transaction::getId).reversed()).limit(8).toList());
    return "admin/dashboard";
  }
}
