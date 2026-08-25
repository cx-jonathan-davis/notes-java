package com.example.notes;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public AuthController(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @GetMapping("/login")
    public String form(Model model) {
        model.addAttribute("error", null);
        model.addAttribute("query", "");
        return "login";
    }

    @PostMapping("/login")
    public String submit(@RequestParam String username,
                         @RequestParam String password,
                         HttpServletRequest request,
                         HttpServletResponse response,
                         Model model) {
        // BCryptPasswordEncoder#matches is constant-time and reads the salt and
        // cost factor out of the stored hash.
        var user = users.findByUsername(username)
                .filter(u -> encoder.matches(password, u.passwordHash()));

        if (user.isPresent()) {
            // Rotate the session id on privilege change to blunt session fixation.
            request.getSession().invalidate();
            HttpSession session = request.getSession(true);
            session.setAttribute("userId", user.get().id());
            session.setAttribute("username", user.get().username());
            return "redirect:/";
        }

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        model.addAttribute("error", "Invalid username or password.");
        model.addAttribute("query", "");
        return "login";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
