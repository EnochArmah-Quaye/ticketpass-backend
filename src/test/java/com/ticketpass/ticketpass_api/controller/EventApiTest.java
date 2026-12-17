package com.ticketpass.ticketpass_api.controller;

import com.jayway.jsonpath.JsonPath;
import com.ticketpass.ticketpass_api.AbstractIntegrationTest;
import com.ticketpass.ticketpass_api.support.TestUsers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType; import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class EventApiTest extends AbstractIntegrationTest {

    @Autowired
    MockMvc mvc;

    private static String eventJson(String title) {
        return """ 
                {"title":"%s","description":"Live music","venue":"Alliance Francaise", 
                "city":"Accra","startsAt":"2031-05-01T18:00:00Z","endsAt":"2031-05-01T22:00:00Z"} 
                """.formatted(title);
    }

    private ResultActions createEvent(String token, String title) throws Exception {
        return mvc.perform(post("/api/v1/events")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(eventJson(title)));
    }

    @Test
    void organizerCreatesEventAndGetsSlug() throws Exception {
        String token = TestUsers.registerOrganizer(mvc);
        createEvent(token, "Accra Jazz Night")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.slug").isNotEmpty())
                .andExpect(jsonPath("$.status").value("DRAFT"));
    }

    @Test
    void buyerCannotCreateEvents() throws Exception {
        createEvent(TestUsers.registerBuyer(mvc), "Nope").andExpect(status().isForbidden());
    }
    @Test void noTokenMeans401() throws Exception {
        mvc.perform(post("/api/v1/events").contentType(MediaType.APPLICATION_JSON)
                .content(eventJson("Nope"))).andExpect(status().isUnauthorized());
    }

    @Test
    void anotherOrganizerGets404AndEventIsUnchanged() throws Exception {

        String tokenA = TestUsers.registerOrganizer(mvc);
        String tokenB = TestUsers.registerOrganizer(mvc);
        String body = createEvent(tokenA, "Original")
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(body, "$.id");

        mvc.perform(put("/api/v1/events/" + id) .header("Authorization", "Bearer " + tokenB)
                .contentType(MediaType.APPLICATION_JSON).content(eventJson("Hijacked")))
                .andExpect(status().isNotFound());

        mvc.perform(get("/api/v1/organizer/events")
                .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk()) .andExpect(jsonPath("$.content[0].title")
                        .value("Original"));

        mvc.perform(get("/api/v1/organizer/events")
                .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk()) .andExpect(jsonPath("$.content").isEmpty());
    }
}
