package com.place2book.internal.controller.Auth;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;


@RestController 
public class AuthController {
    /**
     * Tells the frontend if the user is logged in (200) or not (401)
     */
    @GetMapping("/auth/controller")
    public ResponseEntity<String> getMethodName(Authentication authObject) {
        if(authObject == null || !authObject.isAuthenticated()){
           return ResponseEntity.status(401).body("Not authenticated");
        }
        return ResponseEntity.status(200).body("Authenticated");
    }
}
