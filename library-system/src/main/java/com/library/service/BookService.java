package com.library.service;
import com.library.entity.Book;
import com.library.repository.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class BookService {
  private final BookRepository repo; private final TransactionRepository txs;
  public BookService(BookRepository r, TransactionRepository t) { repo = r; txs = t; }
  public Book findById(Long id) { return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Book not found.")); }
  public List<Book> search(String q, String cat) { return repo.findAll().stream().filter(b -> b.matches(q, cat)).sorted(Comparator.comparing(Book::getTitle)).toList(); }
  public List<Book> available() { return repo.findAll().stream().filter(b -> b.getAvailableCopies() > 0).sorted(Comparator.comparing(Book::getTitle)).toList(); }
  public List<String> categories() { return repo.findAll().stream().map(Book::getCategory).distinct().sorted().toList(); }
  /** Saves a new or edited book. Returns the cover path this save replaced (so the caller can delete an old uploaded file), or null. */
  @Transactional
  public String save(Long id, Book form, boolean removeCover) {
    var dup = repo.findByIsbn(form.getIsbn());
    if (dup.isPresent() && !dup.get().getId().equals(id)) throw new IllegalArgumentException("A book with this ISBN already exists.");
    if (id == null) { form.setAvailableCopies(form.getTotalCopies()); repo.save(form); return null; }
    Book b = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Book not found."));
    int onLoan = b.getTotalCopies() - b.getAvailableCopies();
    if (form.getTotalCopies() < onLoan) throw new IllegalArgumentException("Total copies cannot be less than the " + onLoan + " copies on loan.");
    b.setTitle(form.getTitle()); b.setAuthor(form.getAuthor()); b.setIsbn(form.getIsbn()); b.setCategory(form.getCategory());
    b.setPublisher(form.getPublisher()); b.setPublicationYear(form.getPublicationYear());
    b.setTotalCopies(form.getTotalCopies()); b.setAvailableCopies(form.getTotalCopies() - onLoan);
    String oldCover = b.getCoverImagePath();
    if (form.getCoverImagePath() != null) b.setCoverImagePath(form.getCoverImagePath());   // a new cover always wins
    else if (removeCover) b.setCoverImagePath(null);                                      // otherwise keep the old one unless removal was ticked
    return (oldCover != null && !oldCover.equals(b.getCoverImagePath())) ? oldCover : null;
  }
  public void delete(Long id) {
    if (txs.existsByBookId(id)) throw new IllegalStateException("This book has borrowing history and cannot be deleted.");
    repo.deleteById(id);
  }
}
