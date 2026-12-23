package edu.sst.peertutoringexchange;

import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class PeerTutoringExchangeIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private TutorProfileRepository tutorProfileRepository;

    @Autowired
    private TutoringOfferRepository tutoringOfferRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        tutoringOfferRepository.deleteAll();
        tutorProfileRepository.deleteAll();
    }

    @Test
    void fullLab02WalkthroughUpdatesSearchAndErrorHandling() throws Exception {
        // 1. Create Asha Rao profile (201)
        MvcResult profileResult = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Asha Rao",
                                  "email": "asha@example.test",
                                  "bio": "Teaches Java to beginners",
                                  "tags": ["java", "Java"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Asha Rao"))
                .andExpect(jsonPath("$.email").value("asha@example.test"))
                .andExpect(jsonPath("$.bio").value("Teaches Java to beginners"))
                .andExpect(jsonPath("$.tags", hasSize(1)))
                .andExpect(jsonPath("$.tags[0]").value("java"))
                .andReturn();

        long ashaId = objectMapper.readTree(profileResult.getResponse().getContentAsString()).get("id").asLong();

        // 2. Duplicate email (case-insensitive) -> 409 Conflict
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Duplicate Asha",
                                  "email": "ASHA@EXAMPLE.TEST",
                                  "bio": "Another bio",
                                  "tags": ["java"]
                                }
                                """))
                .andExpect(status().isConflict());

        // 3. Create Java collections practice listing under Asha's profile (201)
        MvcResult offerResult = mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Java collections practice",
                                  "description": "Beginner exercises on lists and maps",
                                  "tags": ["collections"],
                                  "ownerId": %d
                                }
                                """.formatted(ashaId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Java collections practice"))
                .andExpect(jsonPath("$.description").value("Beginner exercises on lists and maps"))
                .andExpect(jsonPath("$.tags[0]").value("collections"))
                .andExpect(jsonPath("$.ownerId").value(ashaId))
                .andReturn();

        long offerId = objectMapper.readTree(offerResult.getResponse().getContentAsString()).get("id").asLong();

        // 4. Mixed-case tag search returns distinct records, empty array when no match
        mockMvc.perform(get("/api/profiles/search").param("tag", "JaVa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(ashaId));

        mockMvc.perform(get("/api/listings/search").param("tag", "COLLECTIONS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(offerId));

        mockMvc.perform(get("/api/listings/search").param("tag", "nonexistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // 5. Retrieve listings by existing owner and unknown owner (404)
        mockMvc.perform(get("/api/listings/by-owner/" + ashaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Java collections practice"));

        mockMvc.perform(get("/api/listings/by-owner/99999"))
                .andExpect(status().isNotFound());

        // 6. PATCH single field preserves remaining fields; explicit null clears optional bio
        mockMvc.perform(patch("/api/profiles/" + ashaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Asha K. Rao"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ashaId))
                .andExpect(jsonPath("$.name").value("Asha K. Rao"))
                .andExpect(jsonPath("$.email").value("asha@example.test"))
                .andExpect(jsonPath("$.bio").value("Teaches Java to beginners"))
                .andExpect(jsonPath("$.tags[0]").value("java"));

        mockMvc.perform(patch("/api/profiles/" + ashaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "bio": null
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bio").isEmpty())
                .andExpect(jsonPath("$.name").value("Asha K. Rao"));

        // Explicit null on required field -> 400 Bad Request
        mockMvc.perform(patch("/api/profiles/" + ashaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": null
                                }
                                """))
                .andExpect(status().isBadRequest());

        // 7. PUT supplies full editable state and preserves ID
        mockMvc.perform(put("/api/listings/" + offerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Java collections & streams",
                                  "description": "Intermediate exercises on lists, maps, and streams",
                                  "tags": ["collections", "streams"],
                                  "ownerId": %d
                                }
                                """.formatted(ashaId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(offerId))
                .andExpect(jsonPath("$.title").value("Java collections & streams"))
                .andExpect(jsonPath("$.tags", hasSize(2)));

        // 8. Missing record & invalid input -> 404 / 400
        mockMvc.perform(get("/api/profiles/99999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/listings/99999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Orphan offer",
                                  "description": "Should fail with 404",
                                  "tags": ["java"],
                                  "ownerId": 99999
                                }
                                """))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "   ",
                                  "email": "not-an-email"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }
}
