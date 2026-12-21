package com.place2book.internal.controller.Auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;


@Controller 
public class LoginController {
     private final String frontendUrl;

     public LoginController(@Value("${app.frontend-url}") String frontendUrl) {
         this.frontendUrl = frontendUrl;
     }

     /**
      * Redirects to the dashboard. 
      * In production the user has to log in with Microsoft first
      */
     @GetMapping("/auth/login")
     public String loginMessage() {
         return "redirect:" + frontendUrl + "/dashboard";
     }
}