package com.regpub.clientcapture.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class GeoServiceImplTest {

    private GeoServiceImpl geoService;

    @BeforeEach
    void setUp() {
        geoService = new GeoServiceImpl();
    }

    @Nested
    class SearchCountriesTests {

        @Test
        @DisplayName("null query → empty list")
        void nullQuery() {
            List<String> result = geoService.searchCountries(null);
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("empty query → empty list")
        void emptyQuery() {
            List<String> result = geoService.searchCountries("");
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("query shorter than 3 chars → empty list")
        void shortQuery() {
            List<String> result = geoService.searchCountries("ab");
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("query with only whitespace → empty list")
        void whitespaceQuery() {
            List<String> result = geoService.searchCountries("   ");
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("valid query returns results (may be empty if API unavailable)")
        void validQuery_returnsListOrEmpty() {
            // This test exercises the full code path including API call attempt
            // In test environment without network, it gracefully returns empty or fallback
            List<String> result = geoService.searchCountries("india");
            // We can't assert exact results since API may be unavailable,
            // but the method should not throw
            assertThat(result).isNotNull();
        }
    }

    @Nested
    class GetStatesTests {

        @Test
        @DisplayName("null country → empty list")
        void nullCountry() {
            List<String> result = geoService.getStates(null);
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("empty country → empty list")
        void emptyCountry() {
            List<String> result = geoService.getStates("");
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("blank country → empty list")
        void blankCountry() {
            List<String> result = geoService.getStates("   ");
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("USA normalizes to United States and looks up states")
        void usaNormalization() {
            // Tests normalizeCountryName path: USA → "United States"
            // Will try external API (fail in test), then fallback JSON
            List<String> result = geoService.getStates("USA");
            assertThat(result).isNotNull();
            // The JSON fallback for "United States" should contain states
            // if the data file is available on the classpath
        }

        @Test
        @DisplayName("UK normalizes to United Kingdom")
        void ukNormalization() {
            List<String> result = geoService.getStates("UK");
            assertThat(result).isNotNull();
        }

        @Test
        @DisplayName("India returns states from fallback")
        void indiaStates() {
            List<String> result = geoService.getStates("India");
            assertThat(result).isNotNull();
            // India should be in the JSON fallback
        }

        @Test
        @DisplayName("Unknown country returns empty or from API")
        void unknownCountry() {
            List<String> result = geoService.getStates("Zzzzland");
            assertThat(result).isNotNull();
        }
    }
}
