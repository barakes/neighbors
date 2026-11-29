package io.github.barakes.neighbors.reminder;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.security.interfaces.ECPublicKey;
import java.util.Base64;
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

/** The reminders API through real HTTP requests: status codes, and no account needed. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ReminderHttpTest {

    private static final AtomicInteger NEXT_ADDRESS = new AtomicInteger(1);

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private SecurityHeadersFilter securityHeaders;

    @Autowired
    private ReminderRepository reminders;

    @Autowired
    private Vapid vapid;

    private MockMvc mvc;
    private String address;
    private String p256dh;
    private final String auth = Base64.getUrlEncoder().withoutPadding().encodeToString(new byte[16]);

    @BeforeEach
    void setUp() {
        reminders.deleteAll();
        mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(securityHeaders).build();
        address = "203.0.113." + NEXT_ADDRESS.getAndIncrement();
        p256dh = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(WebPushCrypto.encodePublic((ECPublicKey) WebPushCrypto.newKeyPair().getPublic()));
    }

    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body).header("CF-Connecting-IP", address);
    }

    private String reminder(String endpoint, int minutes) {
        return "{\"endpoint\":\"" + endpoint + "\",\"p256dh\":\"" + p256dh + "\",\"auth\":\"" + auth
                + "\",\"minutes\":" + minutes + "}";
    }

    @Test
    void theOptionsNeedNoAccount() throws Exception {
        String body = mvc.perform(get("/api/reminders/options"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertTrue(body.contains("\"publicKey\":\"" + vapid.publicKey() + "\""), body);
        assertTrue(body.contains("\"minutes\":[15,60,180]"), body);
    }

    @Test
    void askingAndCancelling() throws Exception {
        mvc.perform(json(post("/api/reminders"), reminder("https://fcm.googleapis.com/fcm/send/a", 15)))
                .andExpect(status().isCreated());
        mvc.perform(json(post("/api/reminders/cancel"), "{\"endpoint\":\"https://fcm.googleapis.com/fcm/send/a\"}"))
                .andExpect(status().isNoContent());
    }

    @Test
    void anAddressThatIsntAPushServiceIs400() throws Exception {
        mvc.perform(json(post("/api/reminders"), reminder("https://example.com/steal", 15)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void tooManyFromOneAddressIs429() throws Exception {
        for (int i = 0; i < 20; i++) {
            mvc.perform(json(post("/api/reminders"), reminder("https://fcm.googleapis.com/fcm/send/" + i, 15)))
                    .andExpect(status().isCreated());
        }
        mvc.perform(json(post("/api/reminders"), reminder("https://fcm.googleapis.com/fcm/send/one-more", 15)))
                .andExpect(status().isTooManyRequests());
    }
}
