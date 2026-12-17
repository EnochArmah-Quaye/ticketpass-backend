package com.ticketpass.ticketpass_api.support;

import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

public final class TestUsers {

    private TestUsers() {}

    /* Registers a new user with a unique email and returns the access token. */
    public static String register(MockMvc mvc, String role) throws Exception {
        String json = """ 
                {"email":"%s","password":"Str0ng!Passw0rd","fullName":"Test User","role":"%s"} 
                """.formatted(UUID.randomUUID() + "@test.dev", role);
        String body = mvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON).content(json))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.accessToken");
    }

    public static String registerOrganizer(MockMvc mvc) throws Exception {
        return register(mvc, "ORGANIZER");
    }

    public static String registerBuyer(MockMvc mvc) throws Exception {
        return register(mvc, "BUYER");
    }
}
