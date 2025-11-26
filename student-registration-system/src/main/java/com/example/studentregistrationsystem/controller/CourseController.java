package com.example.studentregistrationsystem.controller;

import com.example.studentregistrationsystem.entity.Course;
import com.example.studentregistrationsystem.entity.Registration;
import com.example.studentregistrationsystem.entity.Student;
import com.example.studentregistrationsystem.repository.CourseRepository;
import com.example.studentregistrationsystem.repository.RegistrationRepository;
import com.example.studentregistrationsystem.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.time.LocalDate;

@Controller
@RequestMapping("/courses")
public class CourseController {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private RegistrationRepository registrationRepository;

    @Autowired
    private StudentRepository studentRepository;

    @GetMapping
    public String listCourses(Model model, @RequestParam(required = false) String keyword) {
        if (keyword != null && !keyword.isEmpty()) {
            model.addAttribute("courses", courseRepository.searchByTitle(keyword));
        } else {
            model.addAttribute("courses", courseRepository.findAll());
        }
        return "course-list";
    }

    @GetMapping("/new")
    public String showCourseForm(Model model) {
        model.addAttribute("course", new Course());
        return "course-form";
    }

    @PostMapping
    public String saveCourse(@ModelAttribute Course course) {
        courseRepository.save(course);
        return "redirect:/courses";
    }

    @GetMapping("/edit/{id}")
    public String editCourse(@PathVariable Long id, Model model) {
        model.addAttribute("course", courseRepository.findById(id).orElseThrow());
        return "course-form";
    }

    @GetMapping("/delete/{id}")
    public String deleteCourse(@PathVariable Long id) {
        courseRepository.deleteById(id);
        return "redirect:/courses";
    }

    @GetMapping("/register/{id}")
    public String registerCourse(@PathVariable Long id, HttpSession session) {
        Long studentId = (Long) session.getAttribute("userId");
        String userType = (String) session.getAttribute("userType");
        if (studentId == null || !"STUDENT".equals(userType)) {
            return "redirect:/login";
        }

        Student student = studentRepository.findById(studentId).orElseThrow();
        Course course = courseRepository.findById(id).orElseThrow();
        Registration registration = new Registration();
        registration.setStudent(student);
        registration.setCourse(course);
        registration.setRegistrationDate(LocalDate.now());
        registrationRepository.save(registration);
        return "redirect:/courses";
    }

    @GetMapping("/deregister/{id}")
    public String deregisterCourse(@PathVariable Long id, HttpSession session) {
        Long studentId = (Long) session.getAttribute("userId");
        String userType = (String) session.getAttribute("userType");
        if (studentId == null || !"STUDENT".equals(userType)) {
            return "redirect:/login";
        }
        registrationRepository.deleteById(id);
        return "redirect:/student/courses";
    }
}