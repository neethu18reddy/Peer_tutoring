package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.service.TutoringOfferService;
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

@WebMvcTest(TutoringOfferController.class)
class TutoringOfferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TutoringOfferService tutoringOfferService;

    private TutoringOfferResponse sampleOffer() {
        return new TutoringOfferResponse(
                10L,
                "Java collections practice",
                "Beginner exercises on lists and maps",
                List.of("collections"),
                1L
        );
    }

    @Test
    void createReturns201AndResponseDto() throws Exception {
        when(tutoringOfferService.create(any(TutoringOfferCreateRequest.class))).thenReturn(sampleOffer());

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Java collections practice",
                                  "description": "Beginner exercises on lists and maps",
                                  "tags": ["collections"],
                                  "ownerId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.title").value("Java collections practice"))
                .andExpect(jsonPath("$.ownerId").value(1));
    }

    @Test
    void findAllAndByOwnerReturn200() throws Exception {
        when(tutoringOfferService.findAll()).thenReturn(List.of(sampleOffer()));
        when(tutoringOfferService.findByOwnerId(1L)).thenReturn(List.of(sampleOffer()));

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10));

        mockMvc.perform(get("/api/listings/by-owner/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].ownerId").value(1));
    }

    @Test
    void findByOwnerReturns404WhenOwnerMissing() throws Exception {
        when(tutoringOfferService.findByOwnerId(999L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor profile not found"));

        mockMvc.perform(get("/api/listings/by-owner/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void replaceAndPatchBindDtos() throws Exception {
        TutoringOfferResponse updated = new TutoringOfferResponse(
                10L,
                "Java collections practice",
                "Intermediate exercises on maps",
                List.of("collections"),
                1L
        );
        when(tutoringOfferService.replace(eq(10L), any(TutoringOfferReplaceRequest.class))).thenReturn(updated);
        when(tutoringOfferService.patch(eq(10L), any(TutoringOfferPatchRequest.class))).thenReturn(updated);

        mockMvc.perform(put("/api/listings/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Java collections practice",
                                  "description": "Intermediate exercises on maps",
                                  "tags": ["collections"],
                                  "ownerId": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Intermediate exercises on maps"));

        mockMvc.perform(patch("/api/listings/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "Intermediate exercises on maps"
                                }
                                """))
                .andExpect(status().isOk());

        verify(tutoringOfferService).patch(eq(10L), argThat(req ->
                req.hasDescription()
                        && "Intermediate exercises on maps".equals(req.getDescription())
                        && !req.hasTitle()
                        && !req.hasTags()
                        && !req.hasOwnerId()
        ));
    }

    @Test
    void searchByTagReturns200EmptyArrayWhenNoMatches() throws Exception {
        when(tutoringOfferService.searchByTag("haskell")).thenReturn(List.of());

        mockMvc.perform(get("/api/listings/search").param("tag", "haskell"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
