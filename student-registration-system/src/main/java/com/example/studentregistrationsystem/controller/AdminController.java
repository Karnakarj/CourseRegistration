package com.example.studentregistrationsystem.controller;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.studentregistrationsystem.entity.Student;
import com.example.studentregistrationsystem.repository.CourseRepository;
import com.example.studentregistrationsystem.repository.StudentRepository;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @GetMapping("/dashboard")
    public String showDashboard(Model model, HttpSession session) {
        if (session.getAttribute("isAdmin") == null || !((Boolean) session.getAttribute("isAdmin"))) {
            return "redirect:/admin/login";
        }
        model.addAttribute("students", studentRepository.findAll());
        model.addAttribute("courses", courseRepository.findAll());
        return "admin-dashboard";
    }

    @GetMapping("/edit/student/{id}")
    public String showEditStudentForm(@PathVariable Long id, Model model) {
        model.addAttribute("student", studentRepository.findById(id).orElseThrow());
        return "edit-student";
    }

    @PostMapping("/edit/student/{id}")
    public String updateStudent(@PathVariable Long id, @ModelAttribute Student student) {
        Student existingStudent = studentRepository.findById(id).orElseThrow();
        existingStudent.setName(student.getName());
        existingStudent.setMobile(student.getMobile());
        studentRepository.save(existingStudent);
        return "redirect:/admin/dashboard";
    }
}