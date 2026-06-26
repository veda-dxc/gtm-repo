package com.regpub.clientcapture.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.regpub.clientcapture.service.GeoService;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class GeoServiceImpl implements GeoService {

    private static final String REST_COUNTRIES_ALL = "https://restcountries.com/v3.1/all?fields=name";
    private static final String COUNTRIES_NOW_STATES = "https://countriesnow.space/api/v0.1/countries/states";
    private static final String COUNTRY_STATES_FALLBACK_JSON = "data/country-states.json";

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private volatile List<String> cachedCountries;
    private volatile Map<String, List<String>> cachedFallbackStates;

    @Override
    public List<String> searchCountries(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (q.length() < 3) {
            return Collections.emptyList();
        }
        List<String> countries = getAllCountries();
        return countries.stream()
                .filter(name -> name.toLowerCase(Locale.ROOT).contains(q))
                .sorted()
                .limit(20)
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getStates(String country) {
        if (country == null || country.trim().isEmpty()) {
            return Collections.emptyList();
        }

        String normalized = normalizeCountryName(country);

        List<String> statesFromApi = getStatesFromExternalApi(normalized);
        if (!statesFromApi.isEmpty()) {
            return statesFromApi;
        }

        return getStatesFromJsonFallback(normalized);
    }

    private List<String> getStatesFromExternalApi(String country) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, String> body = new HashMap<>();
            body.put("country", country);

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = restTemplate.exchange(
                    COUNTRIES_NOW_STATES,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode data = root.path("data");
                JsonNode states = data.path("states");

                if (states.isArray()) {
                    List<String> values = new ArrayList<>();
                    for (JsonNode stateNode : states) {
                        String name = stateNode.path("name").asText(null);
                        if (name != null && !name.isBlank()) {
                            values.add(name.trim());
                        }
                    }

                    if (!values.isEmpty()) {
                        return values.stream()
                                .distinct()
                                .sorted(String.CASE_INSENSITIVE_ORDER)
                                .collect(Collectors.toList());
                    }
                }
            }
        } catch (Exception ignored) {
            // External geo API is optional. If it fails, JSON fallback below is used.
        }

        return Collections.emptyList();
    }

    private List<String> getStatesFromJsonFallback(String country) {
        Map<String, List<String>> fallbackStates = getFallbackStates();

        return fallbackStates.entrySet().stream()
                .filter(entry -> entry.getKey().equalsIgnoreCase(country))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(Collections.emptyList());
    }

    private Map<String, List<String>> getFallbackStates() {
        if (cachedFallbackStates != null) {
            return cachedFallbackStates;
        }

        synchronized (this) {
            if (cachedFallbackStates != null) {
                return cachedFallbackStates;
            }

            try {
                ClassPathResource resource = new ClassPathResource(COUNTRY_STATES_FALLBACK_JSON);
                if (resource.exists()) {
                    try (InputStream inputStream = resource.getInputStream()) {
                        Map<String, List<String>> loaded = objectMapper.readValue(
                                inputStream,
                                new TypeReference<Map<String, List<String>>>() {}
                        );

                        cachedFallbackStates = normalizeFallbackStateMap(loaded);
                        return cachedFallbackStates;
                    }
                }
            } catch (Exception ignored) {
                // If fallback JSON is missing or invalid, return an empty map instead of failing the page.
            }

            cachedFallbackStates = Collections.emptyMap();
            return cachedFallbackStates;
        }
    }

    private Map<String, List<String>> normalizeFallbackStateMap(Map<String, List<String>> loaded) {
        if (loaded == null || loaded.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, List<String>> normalized = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

        loaded.forEach((country, states) -> {
            if (country == null || country.isBlank() || states == null) {
                return;
            }

            List<String> cleanedStates = states.stream()
                    .filter(Objects::nonNull)
                    .map(String::trim)
                    .filter(value -> !value.isEmpty())
                    .distinct()
                    .sorted(String.CASE_INSENSITIVE_ORDER)
                    .collect(Collectors.toList());

            if (!cleanedStates.isEmpty()) {
                normalized.put(country.trim(), cleanedStates);
            }
        });

        return Collections.unmodifiableMap(normalized);
    }

    private String normalizeCountryName(String country) {
        String value = country == null ? "" : country.trim();

        if (value.equalsIgnoreCase("USA")
                || value.equalsIgnoreCase("U.S.A.")
                || value.equalsIgnoreCase("US")
                || value.equalsIgnoreCase("U.S.")
                || value.equalsIgnoreCase("United States of America")) {
            return "United States";
        }

        if (value.equalsIgnoreCase("UK")
                || value.equalsIgnoreCase("U.K.")
                || value.equalsIgnoreCase("Great Britain")) {
            return "United Kingdom";
        }

        return value;
    }

    private List<String> getAllCountries() {
        if (cachedCountries != null && !cachedCountries.isEmpty()) {
            return cachedCountries;
        }

        synchronized (this) {
            if (cachedCountries != null && !cachedCountries.isEmpty()) {
                return cachedCountries;
            }

            try {
                ResponseEntity<String> response = restTemplate.getForEntity(REST_COUNTRIES_ALL, String.class);
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    JsonNode root = objectMapper.readTree(response.getBody());
                    if (root.isArray()) {
                        List<String> results = new ArrayList<>();
                        for (JsonNode node : root) {
                            String name = node.path("name").path("common").asText(null);
                            if (name != null && !name.isBlank()) {
                                results.add(name.trim());
                            }
                        }
                        if (!results.isEmpty()) {
                            cachedCountries = results.stream()
                                    .distinct()
                                    .sorted(String.CASE_INSENSITIVE_ORDER)
                                    .collect(Collectors.toList());
                            return cachedCountries;
                        }
                    }
                }
            } catch (Exception ignored) {
                // If external country API fails, use Java Locale fallback below.
            }

            Set<String> fallback = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
            for (String iso : Locale.getISOCountries()) {
                Locale locale = new Locale("", iso);
                String display = locale.getDisplayCountry(Locale.ENGLISH);
                if (display != null && !display.isBlank()) {
                    fallback.add(display.trim());
                }
            }

            cachedCountries = new ArrayList<>(fallback);
            return cachedCountries;
        }
    }
}
