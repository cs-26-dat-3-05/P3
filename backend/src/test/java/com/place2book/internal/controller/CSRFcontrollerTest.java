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

import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.not;




@SpringBootTest(properties = "spring.flyway.enabled=false")
@AutoConfigureMockMvc 
@ActiveProfiles("prod") // SSO is only required in prod
public class CSRFcontrollerTest {

    @Autowired
    MockMvc mvc;

    @Test
    void IsAuthenticated() throws Exception {
        mvc.perform(get("/csrf").with(oidcLogin()))
                .andExpect(status().isOk())
                .andExpect(content().string(not(emptyString())));
    }

    @Test
    void isNotAuthenticated() throws Exception {
        mvc.perform(get("/csrf"))
        .andExpect(status().is3xxRedirection());
    }
}
