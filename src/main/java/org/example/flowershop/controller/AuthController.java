package org.example.flowershop.controller;
import java.util.*;
import org.example.flowershop.entity.*;
import org.example.flowershop.repository.*;
import org.example.flowershop.service.*;
import jakarta.servlet.http.*;
import org.springframework.stereotype.*;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
/** Đăng ký, đăng nhập, hồ sơ. */
@Controller
public class AuthController {
    private final AccountRepository accounts;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    public AuthController(AccountRepository accounts) { this.accounts = accounts; }

    @GetMapping({"/Login", "/Register"})
    public String form() { return "view/auth"; }

    @PostMapping("/Login")
    public String login(@RequestParam String username, @RequestParam String password,
            HttpServletRequest req, RedirectAttributes ra) {
        Account a = accounts.findByUsername(username.trim()).orElse(null);
        if (a == null || !encoder.matches(password, a.getPassword())) {
            ra.addFlashAttribute("msg", "Sai tài khoản hoặc mật khẩu");
            return "redirect:/Login";
        }
        HttpSession s = req.getSession();
        req.changeSessionId(); // chống session fixation
        s.setAttribute("uid", a.getId());
        s.setAttribute("name", a.getUsername());
        s.setAttribute("admin", a.isAdmin());
        return a.isAdmin() ? "redirect:/Admin" : "redirect:/";
    }

    @PostMapping("/Register")
    public String register(@RequestParam String username, @RequestParam String password, RedirectAttributes ra) {
        String name = username.trim();
        if (name.isEmpty() || !valid(password) || accounts.findByUsername(name).isPresent()) {
            ra.addFlashAttribute("msg", "Tên đã tồn tại hoặc mật khẩu không hợp lệ (ít nhất 6 ký tự)");
        } else {
            Account a = new Account();
            a.setUsername(name);
            a.setPassword(encoder.encode(password));
            accounts.save(a);
            ra.addFlashAttribute("msg", "Đăng ký thành công, mời đăng nhập");
        }
        return "redirect:/Login";
    }

    @GetMapping("/Logout")
    public String logout(HttpSession s) {
        s.invalidate();
        return "redirect:/";
    }

    @GetMapping("/profilm")
    public String profile(HttpSession s, Model model) {
        model.addAttribute("account", current(s));
        return "view/profile";
    }

    @PostMapping("/UpdateProfile")
    public String update(@RequestParam String fullName, @RequestParam String phone,
            @RequestParam String address, HttpSession s, RedirectAttributes ra) {
        Account a = current(s);
        a.setFullName(fullName);
        a.setPhone(phone);
        a.setAddress(address);
        accounts.save(a);
        ra.addFlashAttribute("msg", "Đã lưu hồ sơ");
        return "redirect:/profilm";
    }

    @PostMapping("/ChangePassword")
    public String password(@RequestParam String oldPassword, @RequestParam String newPassword,
            HttpSession s, RedirectAttributes ra) {
        Account a = current(s);
        boolean ok = encoder.matches(oldPassword, a.getPassword()) && valid(newPassword);
        if (ok) {
            a.setPassword(encoder.encode(newPassword));
            accounts.save(a);
        }
        ra.addFlashAttribute("msg", ok ? "Đã đổi mật khẩu" : "Mật khẩu cũ sai hoặc mật khẩu mới không hợp lệ");
        return "redirect:/profilm";
    }

    private Account current(HttpSession s) {
        return accounts.findById((Integer) s.getAttribute("uid")).orElseThrow();
    }

    private boolean valid(String p) { // BCrypt giới hạn 72 byte
        return p.length() >= 6 && p.getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 72;
    }
}
