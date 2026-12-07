package com.dbapp.controller;

import com.dbapp.service.DatabaseStatusService;
import com.dbapp.service.EmployeeService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;

@Controller
public class EmployeeController {

    private final EmployeeService employees;
    private final DatabaseStatusService status;

    public EmployeeController(EmployeeService employees, DatabaseStatusService status) {
        this.employees = employees;
        this.status = status;
    }

    @GetMapping("/")
    public String dashboard(@RequestParam(defaultValue = "") String q,
                            @RequestParam(defaultValue = "") String department, Model model) {
        var summary = employees.summary();
        model.addAttribute("db", status.check());
        model.addAttribute("summary", summary);
        model.addAttribute("employees", employees.search(q, department));
        model.addAttribute("departments", summary.byDepartment().keySet());
        model.addAttribute("q", q);
        model.addAttribute("department", department);
        model.addAttribute("today", LocalDate.now());
        return "index";
    }

    @PostMapping("/employees")
    public String add(@RequestParam String fullName, @RequestParam String email, @RequestParam String department,
                      @RequestParam String jobTitle, @RequestParam BigDecimal salary,
                      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hiredOn,
                      RedirectAttributes ra) {
        employees.add(fullName, email, department, jobTitle, salary, hiredOn);
        ra.addFlashAttribute("success", "Employee saved to the database.");
        return "redirect:/";
    }

    @GetMapping("/employees/{id}/edit")
    public String editForm(@PathVariable long id, Model model) {
        model.addAttribute("employee", employees.get(id));
        model.addAttribute("departments", employees.departmentCounts().keySet());
        return "edit";
    }

    @PostMapping("/employees/{id}")
    public String update(@PathVariable long id, @RequestParam String fullName, @RequestParam String email,
                         @RequestParam String department, @RequestParam String jobTitle,
                         @RequestParam BigDecimal salary,
                         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hiredOn,
                         RedirectAttributes ra) {
        employees.update(id, fullName, email, department, jobTitle, salary, hiredOn);
        ra.addFlashAttribute("success", "Employee updated.");
        return "redirect:/";
    }

    @PostMapping("/employees/{id}/delete")
    public String delete(@PathVariable long id, RedirectAttributes ra) {
        employees.delete(id);
        ra.addFlashAttribute("success", "Employee deleted.");
        return "redirect:/";
    }
}
