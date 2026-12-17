package com.ticketpass.ticketpass_api.controller;

import com.jayway.jsonpath.JsonPath;
import com.ticketpass.ticketpass_api.AbstractIntegrationTest;
import com.ticketpass.ticketpass_api.support.TestUsers;
import java.util.UUID; import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
public class TicketTypeAndPublicApiTest extends AbstractIntegrationTest{

    @Autowired
    MockMvc mvc;

    private static final String TYPE_JSON = """ 
            {"name":"Regular","pricePesewas":5000,"quantityTotal":100, 
            "salesStart":"2030-01-01T00:00:00Z","salesEnd":"2031-05-01T20:00:00Z"} 
            """;

    private String createEvent(String token, String title) throws Exception {
        String json = """ 
                {"title":"%s","description":"Live music",
                "venue":"Alliance Francaise","city":"Accra", "startsAt":"2031-05-01T18:00:00Z",
                "endsAt":"2031-05-01T22:00:00Z"} 
                """.formatted(title);
        String body = mvc.perform(post("/api/v1/events")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(json))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private ResultActions addType(String token, String eventId, String json) throws Exception {
        return mvc.perform(post("/api/v1/events/" + eventId + "/ticket-types")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions publish(String token, String eventId) throws Exception {
        return mvc.perform(post("/api/v1/events/" + eventId + "/publish")
                .header("Authorization", "Bearer " + token));
    }

    @Test
    void duplicateTicketTypeNameReturns409() throws Exception {
        String token = TestUsers.registerOrganizer(mvc);
        String id = createEvent(token, "Dup " + UUID.randomUUID());
        addType(token, id, TYPE_JSON).andExpect(status().isCreated());
        addType(token, id, TYPE_JSON).andExpect(status().isConflict());
    }

    @Test
    void otherOrganizerCannotAddTicketTypes() throws Exception {
        String id = createEvent(TestUsers.registerOrganizer(mvc), "Owned " + UUID.randomUUID());
        addType(TestUsers.registerOrganizer(mvc), id, TYPE_JSON).andExpect(status().isNotFound());
    }

    @Test
    void publishNeedsATicketTypeAndCannotRepeat() throws Exception {
        String token = TestUsers.registerOrganizer(mvc);
        String id = createEvent(token, "Pub " + UUID.randomUUID());
        publish(token, id).andExpect(status().isConflict());   // no ticket types yet
        addType(token, id, TYPE_JSON).andExpect(status().isCreated());
        publish(token, id).andExpect(status().isOk());
        publish(token, id).andExpect(status().isConflict());   // already published
    }

    @Test
    void draftsAreHiddenAndPublishedEventsAreSearchable() throws Exception {
        String token = TestUsers.registerOrganizer(mvc);
        String unique = "Findme" + UUID.randomUUID().toString().substring(0, 8);
        String id = createEvent(token, unique);
        mvc.perform(get("/api/v1/events").param("q", unique))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content").isEmpty()); // still a draft
        addType(token, id, TYPE_JSON).andExpect(status().isCreated());
        publish(token, id).andExpect(status().isOk());
        mvc.perform(get("/api/v1/events")
                .param("q", unique).param("city", "ACCRA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value( unique));
        mvc.perform(get("/api/v1/events").param("q", "%"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content").isEmpty());  // '%' is not a wildcard
    }

    @Test
    void unknownSlugReturns404() throws Exception {
        mvc.perform(get("/api/v1/events/does-not-exist")).andExpect(status().isNotFound());
    }
}
