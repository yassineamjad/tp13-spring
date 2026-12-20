package edu.mlia.access;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.mock.web.MockHttpSession;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"lab.demo.reader-password=reader-fixture", "lab.demo.admin-password=admin-fixture"})
@AutoConfigureMockMvc
@ActiveProfiles("jpa")
class AccessTest {
    @Autowired MockMvc mvc;
    @Autowired Accounts accounts;
    @Autowired ObjectMapper json;

    @Test
    void usesPersistentRolesAndCustomLogin() throws Exception {
        org.junit.jupiter.api.Assertions.assertNotEquals("reader-fixture", accounts.findById("reader").orElseThrow().passwordHash);
        mvc.perform(get("/login?error")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Identifiants invalides")));
        var loggedIn = mvc.perform(post("/login").with(csrf()).param("username", "reader").param("password", "reader-fixture"))
                .andExpect(redirectedUrl("/account")).andReturn();
        var session = (MockHttpSession) loggedIn.getRequest().getSession(false);
        mvc.perform(get("/account").session(session)).andExpect(status().isOk())
                .andExpect(content().string(containsString("reader")));
        mvc.perform(get("/admin").session(session)).andExpect(status().isForbidden());
        mvc.perform(post("/logout").session(session).with(csrf())).andExpect(redirectedUrl("/login?logout"));
    }

    @Test
    void acceptsValidTokensAndEnforcesRoles() throws Exception {
        mvc.perform(get("/api/profile")).andExpect(status().isUnauthorized());
        String reader = login("reader","reader-fixture");
        mvc.perform(get("/api/profile").header("Authorization", "Bearer " + reader))
                .andExpect(status().isOk()).andExpect(jsonPath("$.username").value("reader"));
        mvc.perform(get("/api/admin").header("Authorization", "Bearer " + reader))
                .andExpect(status().isForbidden());
        String admin = login("admin","admin-fixture");
        mvc.perform(get("/api/admin").header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("ADMIN"));
    }

    private String login(String username, String password) throws Exception {
        var response = mvc.perform(post("/api/auth/login").contentType("application/json")
                        .content(json.writeValueAsString(java.util.Map.of("username",username,"password",password))))
                .andExpect(status().isOk()).andReturn().getResponse();
        return json.readTree(response.getContentAsString()).get("accessToken").asText();
    }
}
