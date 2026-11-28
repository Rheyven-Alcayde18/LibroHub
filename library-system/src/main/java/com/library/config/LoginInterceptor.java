package com.library.config;
import org.springframework.web.servlet.HandlerInterceptor;

import com.library.auth.Account;
import com.library.auth.AdminAccount;
import com.library.auth.UserAccount;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
// Everyone must log in. /admin pages are for admins only, /user pages for users only.
public class LoginInterceptor implements HandlerInterceptor {
  @Override public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object h) throws Exception {
    String uri = req.getRequestURI();
    if (uri.equals("/login") || uri.equals("/signup") || uri.startsWith("/css") || uri.startsWith("/js") || uri.startsWith("/img") || uri.equals("/error")) return true;
    Account a = (Account) req.getSession().getAttribute("account");
    if (a == null) { res.sendRedirect("/login"); return false; }
    if ((uri.startsWith("/admin") && !(a instanceof AdminAccount)) || (uri.startsWith("/user") && !(a instanceof UserAccount))) {
      res.sendRedirect(a.homePath()); return false;
    }
    return true;
  }
}