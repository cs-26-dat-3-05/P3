package com.place2book.internal.controller.Auth;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController 
public class AuthController {
    @GetMapping("/auth/controller")
    public ResponseEntity<String> getMethodName(Authentication authObject) {
        System.out.println(authObject);
        if(authObject == null || !authObject.isAuthenticated()){
           return ResponseEntity.status(401).body("Not authenticated");
        }
        return ResponseEntity.status(200).body("Authenticated");
    }
}
