package com.akshath.shortly.controllers;

import com.akshath.shortly.services.ShortlyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.bean.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.Mockito.*;

@WebMvcTest(ShortlyController.class)
class ShortlyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ShortlyService service;

    @Test
    void createShortUrl_returnsSuccess() throws Exception {
        String originalUrl = "https://example.com/long/path";
        String shortUrl = "http://localhost/abc123";

        when(service.shortenURL(originalUrl)).thenReturn(shortUrl);

        mockMvc.perform(post("/api/shortly/create")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("url", originalUrl))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.result.url").value(originalUrl))
                .andExpect(jsonPath("$.result.shorturl").value(shortUrl));

        verify(service, times(1)).shortenURL(originalUrl);
    }

    @Test
    void createShortUrl_returnsErrorWhenServiceFails() throws Exception {
        String originalUrl = "https://example.com";

        when(service.shortenURL(originalUrl)).thenReturn("");

        mockMvc.perform(post("/api/shortly/create")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("url", originalUrl))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").value("Internal server error"));
    }

    @Test
    void createShortUrl_returnsErrorWhenExceptionThrown() throws Exception {
        String originalUrl = "https://example.com";

        when(service.shortenURL(originalUrl)).thenThrow(new RuntimeException("DB error"));

        mockMvc.perform(post("/api/shortly/create")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("url", originalUrl))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").value("Internal server error"));
    }

    @Test
    void redirect_returnsRedirectWhenFound() throws Exception {
        String id = "abc123";
        String originalUrl = "https://example.com/original";

        when(service.getRedirectionURL(id)).thenReturn(originalUrl);

        mockMvc.perform(get("/" + id))
                .andExpect(status().isSeeOther())
                .andExpect(header().string("Location", originalUrl));

        verify(service, times(1)).getRedirectionURL(id);
    }

    @Test
    void redirect_returns404WhenNotFound() throws Exception {
        String id = "nonexistent";

        when(service.getRedirectionURL(id)).thenReturn("");

        mockMvc.perform(get("/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void redirect_returns500WhenExceptionThrown() throws Exception {
        String id = "badid";

        when(service.getRedirectionURL(id)).thenThrow(new RuntimeException("DB error"));

        mockMvc.perform(get("/" + id))
                .andExpect(status().isInternalServerError());
    }
}
