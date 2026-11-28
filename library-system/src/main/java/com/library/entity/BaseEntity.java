package com.library.entity;
import jakarta.persistence.*;
import java.time.LocalDate;
/** ABSTRACTION: abstract parent for every saved record; subclasses MUST implement displayDetails().
 *  INHERITANCE: id and createdAt are defined once here. ENCAPSULATION: private fields + getters. */
@MappedSuperclass
public abstract class BaseEntity {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  private LocalDate createdAt = LocalDate.now();
  public Long getId() { return id; }
  public LocalDate getCreatedAt() { return createdAt; }
  public abstract String displayDetails();   // POLYMORPHISM: overridden in each child
}
