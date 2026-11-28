package com.library.controller.admin;
import com.library.entity.Transaction;
import com.library.repository.TransactionRepository;
import com.library.service.*;
import java.time.LocalDate;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
/** Borrow, Return and History pages. */
@Controller
public class AdminLoanController {
  private final LibraryService lib; private final TransactionRepository txs; private final BookService books; private final BorrowerService borrowers;
  public AdminLoanController(LibraryService l, TransactionRepository t, BookService b, BorrowerService r) { lib = l; txs = t; books = b; borrowers = r; }
  private List<Transaction> active() { return txs.findByStatus("ACTIVE").stream().sorted(Comparator.comparing(Transaction::getExpectedReturnDate)).toList(); }

  @GetMapping("/admin/borrow")
  public String borrowPage(Model m) {
    m.addAttribute("borrowers", borrowers.search("")); m.addAttribute("books", books.available()); m.addAttribute("active", active());
    m.addAttribute("today", LocalDate.now());
    return "admin/borrow";
  }
  @PostMapping("/admin/borrow")
  public String borrow(@RequestParam Long borrowerId, @RequestParam Long bookId, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate borrowDate, RedirectAttributes ra) {
    try { Transaction t = lib.borrow(borrowerId, bookId, borrowDate); ra.addFlashAttribute("msg", "Book borrowed. Due on " + t.getExpectedReturnDate() + " (" + t.getBorrower().getBorrowerType() + " rules)."); }
    catch (RuntimeException e) { ra.addFlashAttribute("err", e.getMessage()); }
    return "redirect:/admin/borrow";
  }
  @GetMapping("/admin/returns")
  public String returns(@RequestParam(defaultValue = "") String q, Model m) {
    String s = q.toLowerCase().trim();
    m.addAttribute("active", active().stream().filter(t -> s.isEmpty() || t.getBook().getTitle().toLowerCase().contains(s) || t.getBorrower().getFullName().toLowerCase().contains(s) || String.valueOf(t.getId()).equals(s)).toList());
    m.addAttribute("q", q);
    return "admin/returns";
  }
  @PostMapping("/admin/returns/{id}")
  public String doReturn(@PathVariable Long id, RedirectAttributes ra) {
    try {
      Transaction t = lib.returnBook(id);
      ra.addFlashAttribute("msg", t.getFine() > 0 ? String.format("Book returned. %d day(s) late - fine: \u20B1%.2f.", t.getDaysLate(), t.getFine()) : "Book returned.");
    } catch (RuntimeException e) { ra.addFlashAttribute("err", e.getMessage()); }
    return "redirect:/admin/returns";
  }
  /** Overdue list with fines (admin). */
  @GetMapping("/admin/overdue")
  public String overdue(Model m) {
    var rows = txs.findByStatus("ACTIVE").stream().filter(Transaction::isOverdue).sorted(Comparator.comparing(Transaction::getExpectedReturnDate)).toList();
    m.addAttribute("rows", rows);
    m.addAttribute("totalFines", rows.stream().mapToDouble(Transaction::getCurrentFine).sum());
    return "admin/overdue";
  }
  @GetMapping("/admin/history")
  public String history(@RequestParam(defaultValue = "") String q, @RequestParam(defaultValue = "") String status, @RequestParam(required = false) Long borrowerId, Model m) {
    String s = q.toLowerCase().trim();
    m.addAttribute("rows", txs.findAll().stream()
      .filter(t -> borrowerId == null || t.getBorrower().getId().equals(borrowerId))
      .filter(t -> s.isEmpty() || t.getBook().getTitle().toLowerCase().contains(s) || t.getBorrower().getFullName().toLowerCase().contains(s) || String.valueOf(t.getId()).equals(s))
      .filter(t -> status.isEmpty() || t.getDisplayStatus().equals(status))
      .sorted(Comparator.comparing(Transaction::getId).reversed()).toList());
    m.addAttribute("q", q); m.addAttribute("status", status); m.addAttribute("borrowerId", borrowerId);
    return "admin/history";
  }
}
