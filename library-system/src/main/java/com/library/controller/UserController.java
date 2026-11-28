package com.library.controller;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.library.auth.UserAccount;
import com.library.entity.Borrower;
import com.library.entity.Transaction;
import com.library.repository.BorrowerRepository;
import com.library.repository.TransactionRepository;
import com.library.service.BookService;
import com.library.service.BorrowerService;
import com.library.service.LibraryService;

import jakarta.servlet.http.HttpSession;

@Controller
public class UserController {
    private final BookService books;
    private final LibraryService library;
    private final BorrowerRepository borrowers;
    private final BorrowerService borrowerService;
    private final TransactionRepository transactions;

    public UserController(BookService books, LibraryService library, BorrowerRepository borrowers,
                          BorrowerService borrowerService, TransactionRepository transactions) {
        this.books = books;
        this.library = library;
        this.borrowers = borrowers;
        this.borrowerService = borrowerService;
        this.transactions = transactions;
    }

    private Borrower currentBorrower(HttpSession session) {
        UserAccount account = (UserAccount) session.getAttribute("account");
        return borrowers.findByBorrowerCode(account.getBorrowerCode())
                .orElseThrow(() -> new IllegalStateException("Your library profile could not be found."));
    }

    @GetMapping("/user")
    public String catalog(@RequestParam(defaultValue = "") String q,
                          @RequestParam(defaultValue = "") String cat,
                          HttpSession session, Model model) {
        Borrower borrower = currentBorrower(session);
        List<Transaction> active = transactions.findAll().stream()
                .filter(t -> t.getBorrower().getId().equals(borrower.getId()) && "ACTIVE".equals(t.getStatus())).toList();
        long overdue = active.stream().filter(Transaction::isOverdue).count();
        model.addAttribute("books", books.search(q.trim(), cat.trim()));
        model.addAttribute("categories", books.categories());
        model.addAttribute("q", q); model.addAttribute("cat", cat);
        model.addAttribute("borrower", borrower);
        model.addAttribute("borrowerType", borrower.getBorrowerType());
        model.addAttribute("maxBooks", borrower.getMaxBooks());
        model.addAttribute("loanDays", borrower.getLoanDays());
        model.addAttribute("finePerDay", borrower.getFinePerDay());
        model.addAttribute("activeCount", active.size()); model.addAttribute("overdueCount", overdue);
        return "user/catalog";
    }

    @PostMapping("/user/borrow/{id}")
    public String borrow(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        try {
            Transaction tx = library.borrow(currentBorrower(session).getId(), id, LocalDate.now());
            ra.addFlashAttribute("msg", "Borrow successful! “" + tx.getBook().getTitle() + "” was added to your borrowings. Please return it by " + tx.getExpectedReturnDate() + ".");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("err", e.getMessage());
        }
        return "redirect:/user";
    }

    @GetMapping("/user/my-books")
    public String myBooks(HttpSession session, Model model) {
        Borrower borrower = currentBorrower(session);
        List<Transaction> mine = transactions.findAll().stream()
                .filter(t -> t.getBorrower().getId().equals(borrower.getId()))
                .sorted(Comparator.comparing(Transaction::getBorrowDate).reversed()).toList();
        model.addAttribute("active", mine.stream().filter(t -> "ACTIVE".equals(t.getStatus())).toList());
        model.addAttribute("past", mine.stream().filter(t -> "RETURNED".equals(t.getStatus())).toList());
        return "user/mybooks";
    }

    @PostMapping("/user/return/{id}")
    public String returnBook(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        try {
            Borrower borrower = currentBorrower(session);
            Transaction existing = transactions.findById(id).orElseThrow(() -> new IllegalArgumentException("Borrowing record not found."));
            if (!existing.getBorrower().getId().equals(borrower.getId())) throw new IllegalArgumentException("That borrowing record does not belong to your account.");
            library.returnBook(id);
            ra.addFlashAttribute("msg", "Book returned successfully: “" + existing.getBook().getTitle() + "”.");
        } catch (RuntimeException e) { ra.addFlashAttribute("err", e.getMessage()); }
        return "redirect:/user/my-books";
    }

    @GetMapping("/user/profile")
    public String profile(HttpSession session, Model model) {
        model.addAttribute("borrower", currentBorrower(session));
        return "user/profile";
    }

    @PostMapping("/user/profile")
    public String updateProfile(@RequestParam String fullName, @RequestParam String email,
                                @RequestParam String contactNumber, @RequestParam String address,
                                HttpSession session, RedirectAttributes ra) {
        try {
            Borrower current = currentBorrower(session);
            Borrower form = Borrower.ofType(current.getBorrowerType().toLowerCase());
            form.setFullName(fullName); form.setEmail(email); form.setContactNumber(contactNumber); form.setAddress(address);
            borrowerService.save(current.getId(), form);
            ra.addFlashAttribute("msg", "Your profile has been updated successfully.");
        } catch (RuntimeException e) { ra.addFlashAttribute("err", e.getMessage()); }
        return "redirect:/user/profile";
    }
}
