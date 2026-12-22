package com.wattron.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(annotations = Controller.class)
public class GlobalModelAdvice {
    @ModelAttribute
    public void addAuthenticatedUser(Authentication authentication, Model model,
                                     jakarta.servlet.http.HttpServletRequest request) {
        model.addAttribute("currentPath", request.getRequestURI());
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            model.addAttribute("currentUser", authentication);
        }
    }
}
