package com.place2book.internal.controller.Auth;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;


@Controller 
public class LoginController {
     @GetMapping("/auth/login")
     public String loginMessage() {
         return "redirect:http://localhost:5173/dashboard";
     }
}