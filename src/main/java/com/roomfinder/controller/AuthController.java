package com.roomfinder.controller;
import com.roomfinder.model.User;
import com.roomfinder.repository.UserRepository;
import java.util.Map;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    public AuthController(UserRepository users, PasswordEncoder encoder) { this.users = users; this.encoder = encoder; }

    @GetMapping("/login") public String login() { return "login"; }
    @GetMapping("/register") public String registerForm() { return "register"; }

    @PostMapping("/register")
    public String register(@RequestParam("fullName") String fullName, @RequestParam("email") String email,
                           @RequestParam(name = "phone", required = false) String phone, @RequestParam("password") String password,
                           @RequestParam("role") String role, Model m) {
        String e = email.trim().toLowerCase(), err = null;
        if (fullName.isBlank()) err = "Please enter your name.";
        else if (password.length() < 8) err = "Password must be at least 8 characters.";
        else if (!role.equals("TENANT") && !role.equals("LANDLORD")) err = "Choose a valid account type.";
        else if (users.existsByEmail(e)) err = "An account with this email already exists.";
        if (err != null) {
            m.addAttribute("error", err);
            m.addAttribute("form", Map.of("fullName", fullName, "email", email, "phone", phone == null ? "" : phone, "role", role));
            return "register";
        }
        User u = new User();
        u.setFullName(fullName.trim()); u.setEmail(e); u.setPhone(phone);
        u.setPasswordHash(encoder.encode(password)); u.setRole(role);   // ADMIN can never be self-registered
        users.save(u);
        return "redirect:/login?registered";
    }
}
