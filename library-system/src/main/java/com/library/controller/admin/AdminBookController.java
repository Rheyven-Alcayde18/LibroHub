package com.library.controller.admin;

import com.library.entity.Book;
import com.library.service.BookCoverStorage;
import com.library.service.BookService;
import java.io.IOException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/books")
public class AdminBookController {
  private final BookService service;
  private final BookCoverStorage covers;

  public AdminBookController(BookService s, BookCoverStorage c) {
    service = s;
    covers = c;
  }

  @GetMapping
  public String list(@RequestParam(defaultValue = "") String q,
                     @RequestParam(defaultValue = "") String cat, Model m) {
    m.addAttribute("books", service.search(q, cat));
    m.addAttribute("categories", service.categories());
    m.addAttribute("q", q);
    m.addAttribute("cat", cat);
    return "admin/books";
  }

  @PostMapping("/save")
  public String save(@RequestParam(required = false) Long id,
      @RequestParam String title, @RequestParam String author, @RequestParam String isbn,
      @RequestParam String category, @RequestParam(defaultValue = "") String publisher,
      @RequestParam int publicationYear, @RequestParam int totalCopies,
      @RequestParam(required = false) MultipartFile coverImage,
      @RequestParam(defaultValue = "") String coverImageUrl,
      @RequestParam(defaultValue = "false") boolean removeCover,
      RedirectAttributes ra) {
    String newCoverPath = null;   // set only when a file was uploaded in this request
    try {
      if (coverImage != null && !coverImage.isEmpty()) newCoverPath = covers.store(coverImage);
      Book b = new Book();
      b.setTitle(title); b.setAuthor(author); b.setIsbn(isbn); b.setCategory(category);
      b.setPublisher(publisher); b.setPublicationYear(publicationYear); b.setTotalCopies(totalCopies);
      // An uploaded file wins over a pasted link; the Book setter validates whichever is used.
      b.setCoverImagePath(newCoverPath != null ? newCoverPath : coverImageUrl);
      String replaced = service.save(id, b, removeCover);
      covers.delete(replaced);   // removes the old file only if it was an upload (links are ignored)
      ra.addFlashAttribute("msg", "Book saved successfully.");
    } catch (RuntimeException | IOException e) {
      if (newCoverPath != null) covers.delete(newCoverPath);
      ra.addFlashAttribute("err", e.getMessage() == null ? "Unable to save the book cover." : e.getMessage());
    }
    return "redirect:/admin/books";
  }

  @PostMapping("/{id}/delete")
  public String delete(@PathVariable Long id, RedirectAttributes ra) {
    try {
      Book existing = service.findById(id);
      service.delete(id);
      covers.delete(existing.getCoverImagePath());
      ra.addFlashAttribute("msg", "Book deleted.");
    } catch (RuntimeException e) {
      ra.addFlashAttribute("err", e.getMessage());
    }
    return "redirect:/admin/books";
  }
}
