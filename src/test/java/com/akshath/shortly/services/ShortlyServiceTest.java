package com.akshath.shortly.services;

import com.akshath.shortly.repository.Shortly;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShortlyServiceTest {

    @Mock
    private Shortly model;

    @InjectMocks
    private ShortlyService service;

    @Test
    void shortenURL_returnsShortUrl() {
        String originalUrl = "https://example.com/very/long/path";
        String expectedShortUrl = "http://localhost/abc123";

        when(model.create(originalUrl)).thenReturn(expectedShortUrl);

        String result = service.shortenURL(originalUrl);

        assertEquals(expectedShortUrl, result);
        verify(model, times(1)).create(originalUrl);
    }

    @Test
    void shortenURL_returnsEmptyWhenCreationFails() {
        String originalUrl = "https://example.com";

        when(model.create(originalUrl)).thenReturn("");

        String result = service.shortenURL(originalUrl);

        assertEquals("", result);
        verify(model, times(1)).create(originalUrl);
    }

    @Test
    void getRedirectionURL_returnsOriginalUrl() {
        String id = "abc123";
        String expectedUrl = "https://example.com/original";

        when(model.getOriginalURL(id)).thenReturn(expectedUrl);

        String result = service.getRedirectionURL(id);

        assertEquals(expectedUrl, result);
        verify(model, times(1)).getOriginalURL(id);
    }

    @Test
    void getRedirectionURL_returnsEmptyWhenNotFound() {
        String id = "nonexistent";

        when(model.getOriginalURL(id)).thenReturn("");

        String result = service.getRedirectionURL(id);

        assertEquals("", result);
        verify(model, times(1)).getOriginalURL(id);
    }
}
