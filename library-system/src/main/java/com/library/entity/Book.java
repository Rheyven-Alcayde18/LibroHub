package com.library.entity;
import jakarta.persistence.*;
/** INHERITANCE: Book extends BaseEntity. ENCAPSULATION: private fields, validating setters. */
@Entity @Table(name = "books")
public class Book extends BaseEntity {
  /** Shown in lists whenever a book has no cover of its own. */
  public static final String DEFAULT_COVER = "/img/book-placeholder.svg";
  private static final String UPLOAD_PREFIX = "/uploads/books/";
  private static final int MAX_COVER_LENGTH = 255;   // matches the default column size
  private String title, author, category, publisher, coverImagePath;
  @Column(unique = true) private String isbn;
  private int publicationYear, totalCopies, availableCopies;

  public Book() { }   // required by JPA and used by the forms
  /** Convenience constructor; every value still goes through the validating setters. Pass null for no cover. */
  public Book(String title, String author, String isbn, String category, String publisher, int publicationYear, int totalCopies, String coverImagePath) {
    setTitle(title); setAuthor(author); setIsbn(isbn); setCategory(category); setPublisher(publisher);
    setPublicationYear(publicationYear); setTotalCopies(totalCopies); setAvailableCopies(totalCopies); setCoverImagePath(coverImagePath);
  }
  private static String req(String v, String f) { if (v == null || v.isBlank()) throw new IllegalArgumentException(f + " is required."); return v.trim(); }
  public String getTitle() { return title; }       public void setTitle(String v) { title = req(v, "Title"); }
  public String getAuthor() { return author; }     public void setAuthor(String v) { author = req(v, "Author"); }
  public String getIsbn() { return isbn; }         public void setIsbn(String v) { isbn = req(v, "ISBN").replace("-", ""); }
  public String getCategory() { return category; } public void setCategory(String v) { category = req(v, "Category"); }
  /** Raw stored value: an uploaded file path ("/uploads/books/..."), an http(s) URL, or null. */
  public String getCoverImagePath() { return coverImagePath; }
  /** Blank clears the cover. Otherwise only an uploaded-file path or an http(s) URL is accepted. */
  public void setCoverImagePath(String v) {
    if (v == null || v.isBlank()) { coverImagePath = null; return; }
    String c = v.trim();
    if (c.length() > MAX_COVER_LENGTH) throw new IllegalArgumentException("Cover image link is too long (max " + MAX_COVER_LENGTH + " characters).");
    if (!c.startsWith(UPLOAD_PREFIX) && !isWebUrl(c)) throw new IllegalArgumentException("Cover image must be an uploaded file or a valid http(s) image link.");
    coverImagePath = c;
  }
  /** What the UI should display: the cover if set, otherwise the default placeholder. */
  public String getDisplayCoverUrl() { return coverImagePath != null ? coverImagePath : DEFAULT_COVER; }
  private static boolean isWebUrl(String s) {
    try { var u = java.net.URI.create(s); return ("http".equalsIgnoreCase(u.getScheme()) || "https".equalsIgnoreCase(u.getScheme())) && u.getHost() != null; }
    catch (IllegalArgumentException e) { return false; }
  }
  public String getPublisher() { return publisher; } public void setPublisher(String v) { publisher = v == null ? "" : v.trim(); }
  public int getPublicationYear() { return publicationYear; }
  public void setPublicationYear(int v) { if (v < 1000 || v > java.time.Year.now().getValue()) throw new IllegalArgumentException("Publication year is invalid."); publicationYear = v; }
  public int getTotalCopies() { return totalCopies; }
  public void setTotalCopies(int v) { if (v < 1) throw new IllegalArgumentException("Copies must be at least 1."); totalCopies = v; }
  public int getAvailableCopies() { return availableCopies; }
  public void setAvailableCopies(int v) { if (v < 0 || v > totalCopies) throw new IllegalArgumentException("Available copies must be between 0 and total copies."); availableCopies = v; }
  public String getStatus() { return availableCopies > 0 ? "Available" : "Borrowed"; }
  /** POLYMORPHISM (overloading) */
  public boolean matches(String q) { String s = q.toLowerCase(); return title.toLowerCase().contains(s) || author.toLowerCase().contains(s) || isbn.contains(s) || category.toLowerCase().contains(s); }
  public boolean matches(String q, String cat) { return (cat.isBlank() || category.equalsIgnoreCase(cat)) && matches(q); }
  @Override public String displayDetails() { return title + " by " + author + " (" + availableCopies + "/" + totalCopies + ")"; }
}
