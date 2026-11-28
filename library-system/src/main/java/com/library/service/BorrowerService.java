package com.library.service;
import com.library.entity.Borrower;
import com.library.repository.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class BorrowerService {
  private final BorrowerRepository repo; private final TransactionRepository txs;
  public BorrowerService(BorrowerRepository r, TransactionRepository t) { repo = r; txs = t; }
  public List<Borrower> search(String q) { return repo.findAll().stream().filter(b -> b.matches(q)).sorted(Comparator.comparing(Borrower::getFullName)).toList(); }
  @Transactional
  public void save(Long id, Borrower form) {
    var dup = repo.findByEmailIgnoreCase(form.getEmail());
    if (dup.isPresent() && !dup.get().getId().equals(id)) throw new IllegalArgumentException("A borrower with this email is already registered.");
    if (id == null) { Borrower saved = repo.save(form); saved.setBorrowerCode(String.format("BR-%04d", saved.getId())); return; }
    Borrower b = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Borrower not found."));
    b.setFullName(form.getFullName()); b.setEmail(form.getEmail()); b.setContactNumber(form.getContactNumber()); b.setAddress(form.getAddress());
  }
  public void delete(Long id) {
    if (txs.existsByBorrowerId(id)) throw new IllegalStateException("This borrower has borrowing history and cannot be deleted.");
    repo.deleteById(id);
  }
}
