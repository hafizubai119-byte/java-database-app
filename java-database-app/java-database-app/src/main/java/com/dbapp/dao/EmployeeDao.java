package com.dbapp.dao;

import com.dbapp.model.Employee;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

/**
 * Data Access Object written with plain JDBC.
 * Every method: borrow a Connection from the pool -> PreparedStatement -> execute -> map ResultSet -> auto-close.
 */
@Repository
public class EmployeeDao {

    private static final String COLUMNS = "id, full_name, email, department, job_title, salary, hired_on";

    private final DataSource dataSource;

    public EmployeeDao(DataSource dataSource) { this.dataSource = dataSource; }

    public List<Employee> findAll(String q, String department) {
        StringBuilder sql = new StringBuilder("SELECT " + COLUMNS + " FROM employees WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (!q.isEmpty()) {
            sql.append(" AND (LOWER(full_name) LIKE ? OR LOWER(email) LIKE ? OR LOWER(job_title) LIKE ?)");
            String like = "%" + q.toLowerCase() + "%";
            params.add(like); params.add(like); params.add(like);
        }
        if (!department.isEmpty()) {
            sql.append(" AND department = ?");
            params.add(department);
        }
        sql.append(" ORDER BY full_name");

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                List<Employee> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        } catch (SQLException e) {
            throw new DataException("Could not load employees.", e);
        }
    }

    public Optional<Employee> findById(long id) {
        String sql = "SELECT " + COLUMNS + " FROM employees WHERE id = ?";
        try (Connection con = dataSource.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataException("Could not load the employee.", e);
        }
    }

    public long insert(Employee e) {
        String sql = "INSERT INTO employees (full_name, email, department, job_title, salary, hired_on) VALUES (?,?,?,?,?,?)";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, e);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getLong(1) : -1;
            }
        } catch (SQLException ex) {
            throw new DataException("Could not save the employee.", ex);
        }
    }

    public boolean update(Employee e) {
        String sql = "UPDATE employees SET full_name=?, email=?, department=?, job_title=?, salary=?, hired_on=? WHERE id=?";
        try (Connection con = dataSource.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, e);
            ps.setLong(7, e.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DataException("Could not update the employee.", ex);
        }
    }

    public boolean delete(long id) {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM employees WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DataException("Could not delete the employee.", ex);
        }
    }

    /** True if another employee (not excludeId) already uses this email. */
    public boolean emailExists(String email, long excludeId) {
        String sql = "SELECT COUNT(*) FROM employees WHERE LOWER(email) = ? AND id <> ?";
        try (Connection con = dataSource.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email.toLowerCase());
            ps.setLong(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1) > 0;
            }
        } catch (SQLException ex) {
            throw new DataException("Could not check the email address.", ex);
        }
    }

    public long count() {
        try (Connection con = dataSource.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM employees")) {
            rs.next();
            return rs.getLong(1);
        } catch (SQLException ex) {
            throw new DataException("Could not count employees.", ex);
        }
    }

    public BigDecimal averageSalary() {
        try (Connection con = dataSource.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT AVG(salary) FROM employees")) {
            rs.next();
            BigDecimal avg = rs.getBigDecimal(1);
            return avg == null ? BigDecimal.ZERO : avg;
        } catch (SQLException ex) {
            throw new DataException("Could not calculate the average salary.", ex);
        }
    }

    /** SELECT department, COUNT(*) ... GROUP BY department  ->  department -> headcount */
    public Map<String, Long> countByDepartment() {
        String sql = "SELECT department, COUNT(*) AS total FROM employees GROUP BY department ORDER BY total DESC, department";
        try (Connection con = dataSource.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            Map<String, Long> map = new LinkedHashMap<>();
            while (rs.next()) map.put(rs.getString("department"), rs.getLong("total"));
            return map;
        } catch (SQLException ex) {
            throw new DataException("Could not load department totals.", ex);
        }
    }

    private void bind(PreparedStatement ps, Employee e) throws SQLException {
        ps.setString(1, e.getFullName());
        ps.setString(2, e.getEmail());
        ps.setString(3, e.getDepartment());
        ps.setString(4, e.getJobTitle());
        ps.setBigDecimal(5, e.getSalary());
        ps.setDate(6, Date.valueOf(e.getHiredOn()));
    }

    private Employee map(ResultSet rs) throws SQLException {
        Employee e = new Employee();
        e.setId(rs.getLong("id"));
        e.setFullName(rs.getString("full_name"));
        e.setEmail(rs.getString("email"));
        e.setDepartment(rs.getString("department"));
        e.setJobTitle(rs.getString("job_title"));
        e.setSalary(rs.getBigDecimal("salary"));
        e.setHiredOn(rs.getDate("hired_on").toLocalDate());
        return e;
    }
}
