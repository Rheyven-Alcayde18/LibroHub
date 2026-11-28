package com.library.auth;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.library.entity.Borrower;
import com.library.entity.UserLogin;
import com.library.repository.BorrowerRepository;
import com.library.repository.UserLoginRepository;
import com.library.service.BorrowerService;
/** Fixed admin/user logins, plus logins created through Sign up (saved in the database). The user account is linked to borrower BR-0001 (Maria Santos, created by the seeder). */
@Service
public class AuthService {
  private final List<Account> accounts = List.of(new AdminAccount("admin", "admin123"), new UserAccount("user", "user123", "BR-0001"));
  private final UserLoginRepository logins; private final BorrowerService borrowers; private final BorrowerRepository borrowerRepo;
  public AuthService(UserLoginRepository l, BorrowerService b, BorrowerRepository r) { logins = l; borrowers = b; borrowerRepo = r; }

  public Optional<Account> authenticate(String u, String p) {
    Optional<Account> fixed = accounts.stream().filter(a -> a.getUsername().equals(u) && a.passwordMatches(p)).findFirst();
    if (fixed.isPresent()) return fixed;
    return logins.findByUsernameIgnoreCase(u).filter(l -> l.getPassword().equals(p)).map(l -> new UserAccount(l.getUsername(), l.getPassword(), l.getBorrowerCode()));
  }

  /** Creates the borrower profile and the login together. Throws IllegalArgumentException with a friendly message if anything is invalid. */
  @Transactional
  public void register(String username, String password, String confirm, String type, String fullName, String email, String phone, String address) {
    String u = username == null ? "" : username.trim();
    if (!u.matches("^[A-Za-z0-9_.]{3,20}$")) throw new IllegalArgumentException("Username must be 3-20 letters, numbers, dots or underscores.");
    if (password == null || password.length() < 6) throw new IllegalArgumentException("Password must be at least 6 characters.");
    if (!password.equals(confirm)) throw new IllegalArgumentException("Passwords do not match.");
    if (accounts.stream().anyMatch(a -> a.getUsername().equalsIgnoreCase(u)) || logins.findByUsernameIgnoreCase(u).isPresent())
      throw new IllegalArgumentException("That username is already taken.");
    if (!"student".equalsIgnoreCase(type) && !"guest".equalsIgnoreCase(type)) throw new IllegalArgumentException("Select Student or Guest.");
    Borrower b = Borrower.ofType(type);
    b.setFullName(fullName); b.setEmail(email); b.setContactNumber(phone); b.setAddress(address);
    borrowers.save(null, b);
    String code = borrowerRepo.findByEmailIgnoreCase(b.getEmail()).orElseThrow().getBorrowerCode();
    logins.save(new UserLogin(u, password, code));
  }
}