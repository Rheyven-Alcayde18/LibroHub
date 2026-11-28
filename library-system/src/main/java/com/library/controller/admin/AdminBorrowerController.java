package com.library.controller.admin;
import com.library.entity.Borrower;
import com.library.service.BorrowerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller @RequestMapping("/admin/borrowers")
public class AdminBorrowerController {
  private final BorrowerService service;
  public AdminBorrowerController(BorrowerService s) { service = s; }
  @GetMapping
  public String list(@RequestParam(defaultValue = "") String q, Model m) { m.addAttribute("borrowers", service.search(q)); m.addAttribute("q", q); return "admin/borrowers"; }
  @PostMapping("/save")
  public String save(@RequestParam(required = false) Long id, @RequestParam String fullName, @RequestParam String email,
      @RequestParam String contactNumber, @RequestParam String address, @RequestParam(defaultValue = "Student") String borrowerType, RedirectAttributes ra) {
    try {
      Borrower b = Borrower.ofType(borrowerType);   // Student / Faculty / Guest subclass (type is fixed after registration)
      b.setFullName(fullName); b.setEmail(email); b.setContactNumber(contactNumber); b.setAddress(address);
      service.save(id, b); ra.addFlashAttribute("msg", "Borrower saved.");
    } catch (RuntimeException e) { ra.addFlashAttribute("err", e.getMessage()); }
    return "redirect:/admin/borrowers";
  }
  @PostMapping("/{id}/delete")
  public String delete(@PathVariable Long id, RedirectAttributes ra) {
    try { service.delete(id); ra.addFlashAttribute("msg", "Borrower deleted."); } catch (RuntimeException e) { ra.addFlashAttribute("err", e.getMessage()); }
    return "redirect:/admin/borrowers";
  }
}
