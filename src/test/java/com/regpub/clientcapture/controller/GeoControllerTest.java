package com.regpub.clientcapture.controller;

import com.regpub.clientcapture.service.GeoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class GeoControllerTest {

    private MockMvc mockMvc;

    @Mock
    private GeoService geoService;

    @InjectMocks
    private GeoController geoController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(geoController).build();
    }

    @Test
    @DisplayName("GET /api/geo/countries → returns matching countries")
    void searchCountries() throws Exception {
        when(geoService.searchCountries("ind")).thenReturn(List.of("India", "Indonesia"));

        mockMvc.perform(get("/api/geo/countries").param("query", "ind"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("India"))
                .andExpect(jsonPath("$[1]").value("Indonesia"));

        verify(geoService).searchCountries("ind");
    }

    @Test
    @DisplayName("GET /api/geo/states → returns states for country")
    void getStates() throws Exception {
        when(geoService.getStates("India")).thenReturn(List.of("Maharashtra", "Karnataka"));

        mockMvc.perform(get("/api/geo/states").param("country", "India"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("Maharashtra"))
                .andExpect(jsonPath("$[1]").value("Karnataka"));

        verify(geoService).getStates("India");
    }

    @Test
    @DisplayName("GET /api/geo/countries with empty results → returns empty array")
    void searchCountries_empty() throws Exception {
        when(geoService.searchCountries("xyz")).thenReturn(List.of());

        mockMvc.perform(get("/api/geo/countries").param("query", "xyz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }
}
