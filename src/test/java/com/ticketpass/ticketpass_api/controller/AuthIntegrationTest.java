package com.ticketpass.ticketpass_api.controller;

import com.jayway.jsonpath.JsonPath;
import com.ticketpass.ticketpass_api.AbstractIntegrationTest;
import java.util.UUID; import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType; import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
public class AuthIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    MockMvc mvc;

    private static String uniqueEmail() {
        return UUID.randomUUID() + "@test.dev";
    }

    private ResultActions register(String email, String role) throws Exception {
        String json = """
                {"email":"%s","password":"Str0ng!Passw0rd","fullName":"Test User","role":"%s"}"""
                .formatted(email, role);
        return mvc.perform(post("/api/v1/auth/register")
                 .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions login(String email, String password) throws Exception {
        String json = """
                {"email":"%s","password":"%s"}"""
                .formatted(email, password);
        return mvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions refresh(String refreshToken) throws Exception { String json = """ 
            {"refreshToken":"%s"}""".formatted(refreshToken);
        return mvc.perform(post("/api/v1/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private static String field(ResultActions result, String path) throws Exception {
        return JsonPath.read(result.andReturn().getResponse().getContentAsString(), path);
    }

    @Test
    void registerReturns201AndTokens() throws Exception {
        register(uniqueEmail(), "BUYER")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty());
    }

    @Test
    void duplicateEmailReturns409() throws Exception {
        String email = uniqueEmail();
        register(email, "BUYER")
                .andExpect(status().isCreated());
        register(email, "BUYER")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_TAKEN"));
    }

    @Test
    void adminRoleIsRejected() throws Exception {
        register(uniqueEmail(), "ADMIN").andExpect(status().isBadRequest());
    }

    @Test
    void wrongPasswordAndUnknownEmailLookIdentical() throws Exception {
        String email = uniqueEmail();
        register(email, "BUYER");
        login(email, "wrong-password-123")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
        login(uniqueEmail(), "wrong-password-123")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
    }

    @Test
    void meNeedsAValidToken() throws Exception {
        String token = field(register(uniqueEmail(), "BUYER"), "$.accessToken");
        mvc.perform(get("/api/v1/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/me").header("Authorization", "Bearer " + token + "x"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void refreshRotatesAndDetectsReuse() throws Exception {
        String first = field(register(uniqueEmail(), "BUYER"), "$.refreshToken");
        String second = field(refresh(first).andExpect(status().isOk()), "$.refreshToken");
        refresh(first).andExpect(status().isUnauthorized()); // old token reused: rejected
        refresh(second).andExpect(status().isUnauthorized()); // whole family is now revoked
         }

}
