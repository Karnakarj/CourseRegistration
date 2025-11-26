package com.example.studentregistrationsystem.controller;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.studentregistrationsystem.entity.Student;
import com.example.studentregistrationsystem.repository.RegistrationRepository;
import com.example.studentregistrationsystem.repository.StudentRepository;

@Controller
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private RegistrationRepository registrationRepository;

    @GetMapping("/profile")
    public String showProfile(HttpSession session, Model model) {
        Long studentId = (Long) session.getAttribute("userId");
        String userType = (String) session.getAttribute("userType");
        if (studentId == null || !"STUDENT".equals(userType)) {
            return "redirect:/login";
        }
        Student student = studentRepository.findById(studentId).orElseThrow();
        model.addAttribute("student", student);
        return "student-profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@ModelAttribute Student student, HttpSession session) {
        Long studentId = (Long) session.getAttribute("userId");
        Student existingStudent = studentRepository.findById(studentId).orElseThrow();
        existingStudent.setName(student.getName());
        existingStudent.setMobile(student.getMobile());
        studentRepository.save(existingStudent);
        return "redirect:/student/profile";
    }

    @GetMapping("/courses")
    public String showRegisteredCourses(HttpSession session, Model model) {
        Long studentId = (Long) session.getAttribute("userId");
        String userType = (String) session.getAttribute("userType");
        if (studentId == null || !"STUDENT".equals(userType)) {
            return "redirect:/login";
        }
        model.addAttribute("registrations", registrationRepository.findByStudentId(studentId));
        return "student-courses";
    }
}