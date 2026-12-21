package com.place2book.internal.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;

@SpringBootTest(properties = "spring.flyway.enabled=false")
@AutoConfigureMockMvc 
@ActiveProfiles("prod") // SSO is only required in prod
public class AuthControllerTest {

    @Autowired
    MockMvc mvc;

    @Test
    void IsAuthenticated() throws Exception {
        mvc.perform(get("/auth/controller").with(oidcLogin()))
                .andExpect(status().isOk());
    }

    @Test 
    void IsNotAuthenticated() throws Exception {
        mvc.perform(get("/auth/controller"))
                .andExpect(status().is(401))
                .andExpect(content().string("Not authenticated"));
    }

}
