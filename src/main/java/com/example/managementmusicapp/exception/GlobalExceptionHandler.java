package com.example.managementmusicapp.exception;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class GlobalExceptionHandler {

    // 1. Bắt lỗi ResourceNotFoundException (404)
    @ExceptionHandler(ResourceNotFoundException.class)
    public ModelAndView handleResourceNotFound(ResourceNotFoundException ex, Model model) {
        // Trả về trang error.html (mà chúng ta đã tạo)
        ModelAndView mav = new ModelAndView("error");
        mav.addObject("status", "404");
        mav.addObject("error", "Not Found");
        mav.addObject("message", ex.getMessage()); // Hiển thị thông báo "Không tìm thấy..."
        return mav;
    }

    // 2. Bắt các lỗi chung khác (500)
    @ExceptionHandler(Exception.class)
    public ModelAndView handleGlobalException(Exception ex) {
        ModelAndView mav = new ModelAndView("error");
        mav.addObject("status", "500");
        mav.addObject("error", "Internal Server Error");
        mav.addObject("message", "Đã có lỗi không mong muốn xảy ra.");
        // (Bạn nên log 'ex.getMessage()' ra console để debug)
        ex.printStackTrace(); // Log lỗi ra console
        return mav;
    }
}
