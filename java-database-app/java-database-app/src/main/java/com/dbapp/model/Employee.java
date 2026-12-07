package com.dbapp.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Plain Java object that mirrors one row of the employees table. */
public class Employee {
    private Long id;
    private String fullName;
    private String email;
    private String department;
    private String jobTitle;
    private BigDecimal salary;
    private LocalDate hiredOn;

    public Employee() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    public BigDecimal getSalary() { return salary; }
    public void setSalary(BigDecimal salary) { this.salary = salary; }
    public LocalDate getHiredOn() { return hiredOn; }
    public void setHiredOn(LocalDate hiredOn) { this.hiredOn = hiredOn; }

    public String getInitials() {
        String[] p = fullName.trim().split("\\s+");
        String s = p[0].substring(0, 1);
        if (p.length > 1) s += p[p.length - 1].substring(0, 1);
        return s.toUpperCase();
    }
}
