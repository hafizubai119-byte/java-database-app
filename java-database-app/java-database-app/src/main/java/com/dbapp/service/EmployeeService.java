package com.dbapp.service;

import com.dbapp.dao.EmployeeDao;
import com.dbapp.model.Employee;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class EmployeeService {

    private static final BigDecimal MAX_SALARY = new BigDecimal("99999999.99");

    private final EmployeeDao dao;

    public EmployeeService(EmployeeDao dao) { this.dao = dao; }

    public List<Employee> search(String q, String department) {
        return dao.findAll(q == null ? "" : q.trim(), department == null ? "" : department.trim());
    }

    public Employee get(long id) {
        return dao.findById(id).orElseThrow(() -> new ValidationException("Employee not found."));
    }

    public long add(String name, String email, String dept, String title, BigDecimal salary, LocalDate hiredOn) {
        Employee e = build(null, name, email, dept, title, salary, hiredOn);
        return dao.insert(e);
    }

    public void update(long id, String name, String email, String dept, String title, BigDecimal salary, LocalDate hiredOn) {
        get(id);
        dao.update(build(id, name, email, dept, title, salary, hiredOn));
    }

    public void delete(long id) {
        if (!dao.delete(id)) throw new ValidationException("Employee not found.");
    }

    public Summary summary() {
        long total = dao.count();
        Map<String, Long> byDept = dao.countByDepartment();
        return new Summary(total, byDept.size(), dao.averageSalary().setScale(2, RoundingMode.HALF_UP), byDept);
    }

    public Map<String, Long> departmentCounts() { return dao.countByDepartment(); }

    public record Summary(long total, int departments, BigDecimal averageSalary, Map<String, Long> byDepartment) {
        public long percent(long count) { return total == 0 ? 0 : Math.round(count * 100.0 / total); }
    }

    private Employee build(Long id, String name, String email, String dept, String title, BigDecimal salary, LocalDate hiredOn) {
        if (isBlank(name) || isBlank(dept) || isBlank(title)) throw new ValidationException("Name, department and job title are required.");
        if (isBlank(email) || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) throw new ValidationException("Enter a valid email address.");
        if (salary == null || salary.signum() <= 0 || salary.compareTo(MAX_SALARY) > 0) throw new ValidationException("Enter a valid salary greater than zero.");
        if (hiredOn == null || hiredOn.isAfter(LocalDate.now())) throw new ValidationException("Hire date cannot be in the future.");
        String cleanEmail = email.trim().toLowerCase();
        if (dao.emailExists(cleanEmail, id == null ? -1 : id)) throw new ValidationException("Another employee already uses this email.");

        Employee e = new Employee();
        e.setId(id);
        e.setFullName(name.trim());
        e.setEmail(cleanEmail);
        e.setDepartment(dept.trim());
        e.setJobTitle(title.trim());
        e.setSalary(salary.setScale(2, RoundingMode.HALF_UP));
        e.setHiredOn(hiredOn);
        return e;
    }

    private boolean isBlank(String s) { return s == null || s.isBlank(); }
}
