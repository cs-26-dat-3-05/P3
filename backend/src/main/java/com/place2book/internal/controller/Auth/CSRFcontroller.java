package com.place2book.internal.controller.Auth;

import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;



@RestController 
public class CSRFcontroller {
    /**
     * Returns the CSRF token the frontend needs to log out
     */
    @GetMapping("csrf")
    public ResponseEntity<String> requestMethodName(CsrfToken csrfToken) {
        System.out.println("CSRF controller reached");
        return ResponseEntity.ok(csrfToken.getToken());
    }
    
}
