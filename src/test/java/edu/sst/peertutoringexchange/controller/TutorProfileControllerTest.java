package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.service.TutorProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TutorProfileController.class)
class TutorProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TutorProfileService tutorProfileService;

    private TutorProfileResponse sampleProfile() {
        return new TutorProfileResponse(
                1L,
                "Asha Rao",
                "asha@example.test",
                "Teaches Java to beginners",
                List.of("java")
        );
    }

    @Test
    void createReturns201AndResponseDto() throws Exception {
        when(tutorProfileService.create(any(TutorProfileCreateRequest.class))).thenReturn(sampleProfile());

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Asha Rao",
                                  "email": "asha@example.test",
                                  "bio": "Teaches Java to beginners",
                                  "tags": ["java"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Asha Rao"))
                .andExpect(jsonPath("$.email").value("asha@example.test"))
                .andExpect(jsonPath("$.tags[0]").value("java"));
    }

    @Test
    void findAllReturns200List() throws Exception {
        when(tutorProfileService.findAll()).thenReturn(List.of(sampleProfile()));

        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Asha Rao"));
    }

    @Test
    void findByIdReturns404WhenMissing() throws Exception {
        when(tutorProfileService.findById(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor profile not found"));

        mockMvc.perform(get("/api/profiles/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void replaceAndPatchBindDtosAndTrackFieldPresence() throws Exception {
        TutorProfileResponse updated = new TutorProfileResponse(
                1L,
                "Asha Rao",
                "asha@example.test",
                null,
                List.of("java", "spring")
        );
        when(tutorProfileService.replace(eq(1L), any(TutorProfileReplaceRequest.class))).thenReturn(updated);
        when(tutorProfileService.patch(eq(1L), any(TutorProfilePatchRequest.class))).thenReturn(updated);

        mockMvc.perform(put("/api/profiles/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Asha Rao",
                                  "email": "asha@example.test",
                                  "bio": null,
                                  "tags": ["java", "spring"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tags[1]").value("spring"));

        mockMvc.perform(patch("/api/profiles/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "bio": null
                                }
                                """))
                .andExpect(status().isOk());

        verify(tutorProfileService).patch(eq(1L), argThat(req ->
                req.hasBio()
                        && req.getBio() == null
                        && !req.hasName()
                        && !req.hasEmail()
                        && !req.hasTags()
        ));
    }

    @Test
    void searchByTagReturns200EmptyArrayWhenNoMatches() throws Exception {
        when(tutorProfileService.searchByTag("rust")).thenReturn(List.of());

        mockMvc.perform(get("/api/profiles/search").param("tag", "rust"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
