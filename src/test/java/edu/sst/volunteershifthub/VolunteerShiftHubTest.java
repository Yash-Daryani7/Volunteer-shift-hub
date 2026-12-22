package edu.sst.volunteershifthub;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@SpringBootTest
@AutoConfigureMockMvc
@org.springframework.test.context.TestExecutionListeners(
    listeners = org.springframework.test.context.support.DependencyInjectionTestExecutionListener.class,
    mergeMode = org.springframework.test.context.TestExecutionListeners.MergeMode.REPLACE_DEFAULTS)

@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:hubtest;DB_CLOSE_DELAY=-1")
class VolunteerShiftHubTest {
    @Autowired MockMvc mvc;

    @Test
    void profileAndListingLifecycle() throws Exception {
        String profile = """
            {"organizationName":"River Cleanup Collective","contactEmail":"river@example.test",
             "mission":"Organizes cleanups","causes":["Environment"]}
            """;
        String response = mvc.perform(post("/api/profiles").contentType(APPLICATION_JSON).content(profile))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.id").exists())
            .andReturn().getResponse().getContentAsString();
        long ownerId = new com.fasterxml.jackson.databind.ObjectMapper().readTree(response).get("id").asLong();
        mvc.perform(post("/api/profiles").contentType(APPLICATION_JSON).content(profile))
            .andExpect(status().isConflict());
        mvc.perform(get("/api/profiles/search").param("tag", "ENVIRONMENT"))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].organizationName").value("River Cleanup Collective"));
        String shift = """
            {"title":"Riverside sorting shift","description":"Saturday 09:00 at east entrance",
             "causeTags":["cleanup"],"ownerId":%d}
            """.formatted(ownerId);
        String listing = mvc.perform(post("/api/listings").contentType(APPLICATION_JSON).content(shift))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id = new com.fasterxml.jackson.databind.ObjectMapper().readTree(listing).get("id").asLong();
        mvc.perform(patch("/api/listings/{id}", id).contentType(APPLICATION_JSON).content("{\"title\":\"Sorting\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Sorting"))
            .andExpect(jsonPath("$.description").value("Saturday 09:00 at east entrance"));
        mvc.perform(get("/api/listings/by-owner/{id}", ownerId))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(id));
        mvc.perform(get("/api/listings/search").param("tag", "CLEANUP"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/listings/by-owner/999999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/profiles/999999")).andExpect(status().isNotFound());
        mvc.perform(post("/api/profiles").contentType(APPLICATION_JSON).content("{}"))
            .andExpect(status().isBadRequest());
    }
}

