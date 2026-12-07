package io.github.barakes.neighbors.inbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import io.github.barakes.neighbors.TestcontainersConfiguration;
import io.github.barakes.neighbors.web.SecurityHeadersFilter;

/** Suggestions and feedback through real HTTP requests: anyone sends, only the admin reads. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class InboxHttpTest {

    private static final String ADMIN = "Bearer test-admin-password-only-for-tests-0123456789";
    private static final AtomicInteger NEXT_ADDRESS = new AtomicInteger(1);

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private SecurityHeadersFilter securityHeaders;

    @Autowired
    private SuggestionRepository suggestions;

    @Autowired
    private FeedbackRepository feedback;

    private MockMvc mvc;
    private String address;

    @BeforeEach
    void setUp() {
        suggestions.deleteAll();
        feedback.deleteAll();
        mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(securityHeaders).build();
        address = "198.51.100." + NEXT_ADDRESS.getAndIncrement();
    }

    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body).header("CF-Connecting-IP", address);
    }

    private MockHttpServletRequestBuilder asAdmin(MockHttpServletRequestBuilder request) {
        return request.header("Authorization", ADMIN).header("CF-Connecting-IP", address);
    }

    @Test
    void aSuggestedTaskReachesTheAdminCleanedUp() throws Exception {
        mvc.perform(json(post("/api/suggestions"), "{\"text\":\"  להשקות\\n  את העציץ \"}")).andExpect(status().isNoContent());
        mvc.perform(asAdmin(get("/api/admin/inbox")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.suggestions[0].text").value("להשקות את העציץ"));
    }

    @Test
    void feedbackIsARatingOrWordsOrBoth() throws Exception {
        mvc.perform(json(post("/api/feedback"), "{\"rating\":4}")).andExpect(status().isNoContent());
        mvc.perform(json(post("/api/feedback"), "{\"missing\":\"עוד משימות בחוץ\"}")).andExpect(status().isNoContent());
        mvc.perform(json(post("/api/feedback"), "{\"rating\":5,\"missing\":\"מוזיקה\"}")).andExpect(status().isNoContent());
        assertEquals(3, feedback.count());
    }

    @Test
    void whatIsntASuggestionOrFeedbackIsRefused() throws Exception {
        mvc.perform(json(post("/api/suggestions"), "{\"text\":\" \"}")).andExpect(status().isBadRequest());
        mvc.perform(json(post("/api/suggestions"), "{\"text\":\"" + "א".repeat(41) + "\"}")).andExpect(status().isBadRequest());
        mvc.perform(json(post("/api/feedback"), "{}")).andExpect(status().isBadRequest());
        mvc.perform(json(post("/api/feedback"), "{\"rating\":6}")).andExpect(status().isBadRequest());
        mvc.perform(json(post("/api/feedback"), "{\"missing\":\"" + "א".repeat(501) + "\"}")).andExpect(status().isBadRequest());
        assertEquals(0, suggestions.count() + feedback.count());
    }

    @Test
    void tooManyFromOneAddressAreStopped() throws Exception {
        for (int i = 0; i < 10; i++) {
            mvc.perform(json(post("/api/feedback"), "{\"rating\":3}")).andExpect(status().isNoContent());
        }
        mvc.perform(json(post("/api/feedback"), "{\"rating\":3}")).andExpect(status().isTooManyRequests());
    }

    @Test
    void onlyTheAdminReadsAndWrongGuessesAreLimited() throws Exception {
        mvc.perform(get("/api/admin/inbox").header("CF-Connecting-IP", address)).andExpect(status().isUnauthorized());
        for (int i = 0; i < 4; i++) {
            mvc.perform(get("/api/admin/inbox").header("Authorization", "Bearer guess" + i).header("CF-Connecting-IP", address))
                    .andExpect(status().isUnauthorized());
        }
        // Five wrong: now even the right password waits.
        mvc.perform(asAdmin(get("/api/admin/inbox"))).andExpect(status().isTooManyRequests());
    }

    @Test
    void theAdminDeletesWhatWasHandled() throws Exception {
        mvc.perform(json(post("/api/suggestions"), "{\"text\":\"לשיר שיר\"}")).andExpect(status().isNoContent());
        long id = suggestions.findAll().getFirst().getId();
        mvc.perform(asAdmin(delete("/api/admin/suggestions/" + id))).andExpect(status().isNoContent());
        assertEquals(0, suggestions.count());
    }
}
