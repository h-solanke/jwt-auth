package com.example.jwtdemo;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class JwtDemoApplicationTests {

    @Autowired
    MockMvc mvc;

    private String login(String username, String password) throws Exception {
        String body = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"%s\",\"password\":\"%s\"}".formatted(username, password)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    @Test
    void publicEndpointNeedsNoToken() throws Exception {
        mvc.perform(get("/api/public/hello")).andExpect(status().isOk());
    }

    @Test
    void protectedEndpointRejectsMissingOrBadToken() throws Exception {
        mvc.perform(get("/api/user/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/user/me").header("Authorization", "Bearer not.a.token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userCanSeeProfileButNotAdmin() throws Exception {
        String auth = "Bearer " + login("user", "password123");
        mvc.perform(get("/api/user/me").header("Authorization", auth)).andExpect(status().isOk());
        mvc.perform(get("/api/admin/dashboard").header("Authorization", auth)).andExpect(status().isForbidden());
    }

    @Test
    void adminCanSeeDashboard() throws Exception {
        String auth = "Bearer " + login("admin", "admin12345");
        mvc.perform(get("/api/admin/dashboard").header("Authorization", auth)).andExpect(status().isOk());
    }
}
