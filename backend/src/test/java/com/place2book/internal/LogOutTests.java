package com.place2book.internal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;

import static org.hamcrest.Matchers.containsString;

@AutoConfigureMockMvc 
@SpringBootTest 
@ActiveProfiles("dev")
public class LogOutTests {

    @Autowired
    MockMvc mvc;


    // logout //
    @Test
    void successfulLogout() throws Exception {
        mvc.perform(post("/logout")
            .header("Origin", "http://localhost:5173")
            .with(oidcLogin())
            .with(csrf().asHeader()))
            .andExpect(status().isOk())
            .andExpect(unauthenticated());
    }

    // without csrf token //
    @Test 
    void unsuccessfulLogout() throws Exception {
        mvc.perform(post("/logout")
            .header("Origin", "http://localhost:5173")
            .with(oidcLogin()))
            .andExpect(status().is(403));
    }

    //  with invalid CSRF token //
    @Test
    void invalidCsrfToken() throws Exception {
        mvc.perform(post("/logout")
            .header("Origin", "http://localhost:5173")
            .with(oidcLogin())
            .with(csrf().asHeader().useInvalidToken()))
            .andExpect(status().is(403));
    }


    // CORS //
    // preflight check if it allows requests from origin React, for logout //
    @Test
    void AllowedOriginRequest() throws Exception {
        mvc.perform(options("/logout")
            .header("Origin", "http://localhost:5173")
            .header("Access-Control-Request-Method", "POST")
            .header("Access-Control-Request-Headers", "X-CSRF-TOKEN"))
            .andExpect(status().isOk())
            .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"))
            .andExpect(header().string("Access-Control-Allow-Methods", containsString("POST")))
            .andExpect(header().string("Access-Control-Allow-Headers", containsString("X-CSRF-TOKEN")))
            .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    // check if it rejects disallowed origins //
    // CORS with disallowed origin
    @Test
    void disallowedOriginRequest() throws Exception {
        mvc.perform(options("/logout")
            .header("Origin", "http://bobandalice.com")
            .header("Access-Control-Request-Method", "POST")
            .header("Access-Control-Request-Headers", "X-CSRF-TOKEN"))
            .andExpect(status().is(403));
    }
    
}
