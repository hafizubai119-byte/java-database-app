package com.dbapp.config;

import com.dbapp.dao.EmployeeDao;
import com.dbapp.service.EmployeeService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Inserts demo rows the first time the app runs against an empty table. */
@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seed(EmployeeDao dao, EmployeeService service) {
        return args -> {
            if (dao.count() > 0) return;
            LocalDate t = LocalDate.now();
            service.add("Ayesha Khan", "ayesha.khan@example.com", "Engineering", "Backend Developer", new BigDecimal("2400"), t.minusYears(3));
            service.add("Bilal Ahmed", "bilal.ahmed@example.com", "Engineering", "Frontend Developer", new BigDecimal("2200"), t.minusYears(2));
            service.add("Sara Malik", "sara.malik@example.com", "Design", "UI/UX Designer", new BigDecimal("2000"), t.minusMonths(20));
            service.add("Hamza Raza", "hamza.raza@example.com", "Marketing", "SEO Specialist", new BigDecimal("1700"), t.minusMonths(14));
            service.add("Fatima Noor", "fatima.noor@example.com", "HR", "HR Manager", new BigDecimal("2100"), t.minusYears(4));
            service.add("Usman Ali", "usman.ali@example.com", "Engineering", "Database Administrator", new BigDecimal("2600"), t.minusYears(5));
            service.add("Hira Siddiqui", "hira.siddiqui@example.com", "Marketing", "Content Strategist", new BigDecimal("1650"), t.minusMonths(6));
            service.add("Zain Abbas", "zain.abbas@example.com", "Finance", "Accountant", new BigDecimal("1900"), t.minusMonths(30));
        };
    }
}
