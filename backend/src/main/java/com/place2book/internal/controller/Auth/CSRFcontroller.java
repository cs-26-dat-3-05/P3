package com.place2book.internal.controller.Auth;

import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;



@RestController 
public class CSRFcontroller {
    @GetMapping("csrf")
    public ResponseEntity<String> requestMethodName(CsrfToken csrfToken) {
        System.out.println("CSRF controller reached");
        return ResponseEntity.ok(csrfToken.getToken());
    }
    
}
