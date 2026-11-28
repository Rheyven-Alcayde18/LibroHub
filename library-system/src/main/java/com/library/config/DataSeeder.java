package com.library.config;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.library.entity.Book;
import com.library.entity.Borrower;
import com.library.entity.FacultyBorrower;
import com.library.entity.GuestBorrower;
import com.library.entity.StudentBorrower;
import com.library.repository.BookRepository;
import com.library.repository.BorrowerRepository;
import com.library.service.BorrowerService;
/** Adds starter records once, only when the tables are empty. */
@Component
public class DataSeeder implements CommandLineRunner {
  private final BookRepository books; private final BorrowerRepository borrowers; private final BorrowerService bs;
  public DataSeeder(BookRepository b, BorrowerRepository r, BorrowerService s) { books = b; borrowers = r; bs = s; }
  private void book(String t, String a, String i, String c, String p, int y, int n) {
    if (books.findByIsbn(i).isPresent()) return; // already there, skip
    Book b = new Book(); b.setTitle(t); b.setAuthor(a); b.setIsbn(i); b.setCategory(c); b.setPublisher(p); b.setPublicationYear(y); b.setTotalCopies(n); b.setAvailableCopies(n); books.save(b);
  }
  private void borrower(Borrower b, String name, String email, String phone, String address) {
    b.setFullName(name); b.setEmail(email); b.setContactNumber(phone); b.setAddress(address); bs.save(null, b);
  }
  @Override public void run(String... args) {
    // Added by ISBN, so new titles also appear in an existing database.
    book("Clean Code", "Robert C. Martin", "9780132350884", "Technology", "Prentice Hall", 2008, 3);
    book("Noli Me Tangere", "Jose Rizal", "9789712714979", "Fiction", "Anvil", 1887, 2);
    book("A Brief History of Time", "Stephen Hawking", "9780553380163", "Science", "Bantam", 1988, 4);
    book("El Filibusterismo", "Jose Rizal", "9789712715068", "Fiction", "Anvil", 1891, 2);
    book("The Pragmatic Programmer", "Andrew Hunt", "9780135957059", "Technology", "Addison-Wesley", 2019, 3);
    book("Introduction to Algorithms", "Thomas H. Cormen", "9780262046305", "Technology", "MIT Press", 2022, 2);
    book("Cosmos", "Carl Sagan", "9780345539434", "Science", "Ballantine", 2013, 3);
    book("The Selfish Gene", "Richard Dawkins", "9780198788607", "Science", "Oxford University Press", 2016, 2);
    book("To Kill a Mockingbird", "Harper Lee", "9780061120084", "Fiction", "Harper", 2006, 4);
    book("1984", "George Orwell", "9780451524935", "Fiction", "Signet Classic", 1961, 3);
    book("Sapiens", "Yuval Noah Harari", "9780062316110", "History", "Harper", 2015, 3);
    book("Guns, Germs, and Steel", "Jared Diamond", "9780393354324", "History", "W. W. Norton", 2017, 2);
    book("Atomic Habits", "James Clear", "9780735211292", "Self-Help", "Avery", 2018, 4);
    book("Thinking, Fast and Slow", "Daniel Kahneman", "9780374533557", "Psychology", "Farrar, Straus and Giroux", 2013, 2);
    book("The Great Gatsby", "F. Scott Fitzgerald", "9780743273565", "Fiction", "Scribner", 2004, 3);
    if (borrowers.count() == 0) {
      borrower(new StudentBorrower(), "Maria Santos", "maria@example.com", "09171234567", "Dasmarinas, Cavite");   // BR-0001 (linked to the 'user' login)
      borrower(new FacultyBorrower(), "Dr. Jose Reyes", "jreyes@example.com", "09181234567", "Imus, Cavite");
      borrower(new GuestBorrower(), "Ana Cruz", "ana@example.com", "09191234567", "Bacoor, Cavite");
    }
  }
}