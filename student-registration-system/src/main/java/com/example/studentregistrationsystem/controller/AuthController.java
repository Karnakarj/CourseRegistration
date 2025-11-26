package com.example.studentregistrationsystem.controller;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.studentregistrationsystem.entity.Admin;
import com.example.studentregistrationsystem.entity.Student;
import com.example.studentregistrationsystem.repository.AdminRepository;
import com.example.studentregistrationsystem.repository.StudentRepository;

@Controller
public class AuthController {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private AdminRepository adminRepository;

    @GetMapping("/")
    public String showLandingPage() {
        return "index";
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("student", new Student());
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute Student student, Model model) {
        // Check if email already exists
        if (studentRepository.findByEmail(student.getEmail()) != null) {
            model.addAttribute("error", "Email already in use");
            return "register";
        }
        studentRepository.save(student);
        return "redirect:/student/login";
    }

    @GetMapping("/student/login")
    public String showStudentLoginForm() {
        return "student-login";
    }

    @PostMapping("/student/login")
    public String studentLogin(@RequestParam String email, @RequestParam String password, HttpSession session, Model model) {
        Student student = studentRepository.findByEmail(email);
        if (student != null && student.getPassword().equals(password)) {
            session.setAttribute("userId", student.getId());
            session.setAttribute("userType", "STUDENT");
            return "redirect:/student/profile";
        }
        model.addAttribute("error", "Invalid email or password");
        return "student-login";
    }

    @GetMapping("/admin/login")
    public String showAdminLoginForm() {
        return "admin-login";
    }

    @PostMapping("/admin/login")
    public String adminLogin(@RequestParam String username, @RequestParam String password, HttpSession session, Model model) {
        Admin admin = adminRepository.findByUsername(username);
        if (admin != null && admin.getPassword().equals(password)) {
            session.setAttribute("userId", admin.getId());
            session.setAttribute("userType", "ADMIN");
            session.setAttribute("isAdmin", true);
            return "redirect:/admin/dashboard";
        }
        model.addAttribute("error", "Invalid username or password");
        return "admin-login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}