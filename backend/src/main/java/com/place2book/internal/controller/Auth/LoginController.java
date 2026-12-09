package com.place2book.internal.controller.Auth;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class LoginController {
     @GetMapping("/auth/login")
     @ResponseBody
     public String loginMessage() {
         return "Du har nu logget ind med succes";
     }
}