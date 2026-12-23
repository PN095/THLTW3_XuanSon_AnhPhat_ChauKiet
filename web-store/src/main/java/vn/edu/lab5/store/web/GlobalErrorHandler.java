package vn.edu.lab5.store.web;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.server.ResponseStatusException;

@ControllerAdvice
public class GlobalErrorHandler {
    @ExceptionHandler(ResponseStatusException.class)
    public String handleStatus(ResponseStatusException exception, Model model) {
        model.addAttribute("status", exception.getStatusCode().value());
        model.addAttribute("errorMessage", exception.getReason() == null
                ? "Yêu cầu không hợp lệ." : exception.getReason());
        return "error";
    }

    @ExceptionHandler(ResourceAccessException.class)
    public String handleUnavailable(ResourceAccessException exception, Model model) {
        model.addAttribute("status", HttpStatus.SERVICE_UNAVAILABLE.value());
        model.addAttribute("errorMessage",
                "Một dịch vụ đang tạm thời không khả dụng. Vui lòng thử lại sau ít phút.");
        return "error";
    }
}
