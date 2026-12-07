package com.dbapp.controller;

import com.dbapp.dao.DataException;
import com.dbapp.service.ValidationException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Shows rule violations and database errors as friendly messages instead of error pages. */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ValidationException.class)
    public String validation(ValidationException e, HttpServletRequest req, RedirectAttributes ra) {
        return back(e.getMessage(), req, ra);
    }

    @ExceptionHandler(DataException.class)
    public String database(DataException e, HttpServletRequest req, RedirectAttributes ra) {
        return back(e.getMessage() + " Please check the database connection.", req, ra);
    }

    private String back(String msg, HttpServletRequest req, RedirectAttributes ra) {
        ra.addFlashAttribute("error", msg);
        String ref = req.getHeader("Referer");
        return "redirect:" + (ref != null && !ref.isBlank() ? ref : "/");
    }
}
