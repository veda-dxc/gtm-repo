package com.regpub.clientcapture.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.regpub.clientcapture.service.GeoService;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class GeoServiceImpl implements GeoService {

    private static final String REST_COUNTRIES_ALL = "https://restcountries.com/v3.1/all?fields=name";
    private static final String COUNTRIES_NOW_STATES = "https://countriesnow.space/api/v0.1/countries/states";

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private volatile List<String> cachedCountries;

    private static final Map<String, List<String>> FALLBACK_STATES = new ConcurrentHashMap<>();
    static {
        FALLBACK_STATES.put("India", Arrays.asList("Andhra Pradesh","Bihar","Delhi","Gujarat","Karnataka","Kerala","Maharashtra","Tamil Nadu","Telangana","Uttar Pradesh","West Bengal"));
        FALLBACK_STATES.put("United States", Arrays.asList("California","Florida","Illinois","New Jersey","New York","Texas","Washington"));
        FALLBACK_STATES.put("Australia", Arrays.asList("New South Wales","Queensland","South Australia","Tasmania","Victoria","Western Australia"));
        FALLBACK_STATES.put("Canada", Arrays.asList("Alberta","British Columbia","Manitoba","Ontario","Quebec"));
        FALLBACK_STATES.put("Germany", Arrays.asList("Bavaria","Berlin","Hamburg","Hesse","Saxony"));
        FALLBACK_STATES.put("United Kingdom", Arrays.asList("England","Northern Ireland","Scotland","Wales"));
    }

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
        String normalized = country.trim();

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            Map<String, String> body = new HashMap<>();
            body.put("country", normalized);
            HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = restTemplate.exchange(COUNTRIES_NOW_STATES, HttpMethod.POST, entity, String.class);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode data = root.path("data");
                JsonNode states = data.path("states");
                if (states.isArray()) {
                    List<String> values = new ArrayList<>();
                    for (JsonNode s : states) {
                        String name = s.path("name").asText(null);
                        if (name != null && !name.isBlank()) {
                            values.add(name);
                        }
                    }
                    if (!values.isEmpty()) {
                        return values.stream().sorted().collect(Collectors.toList());
                    }
                }
            }
        } catch (Exception ignored) {
        }

        return FALLBACK_STATES.entrySet().stream()
                .filter(e -> e.getKey().equalsIgnoreCase(normalized))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(Collections.emptyList());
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
                                results.add(name);
                            }
                        }
                        if (!results.isEmpty()) {
                            cachedCountries = results.stream().distinct().sorted().collect(Collectors.toList());
                            return cachedCountries;
                        }
                    }
                }
            } catch (Exception ignored) {
            }

            Set<String> fallback = new TreeSet<>();
            for (String iso : Locale.getISOCountries()) {
                Locale locale = new Locale("", iso);
                String display = locale.getDisplayCountry(Locale.ENGLISH);
                if (display != null && !display.isBlank()) {
                    fallback.add(display);
                }
            }
            cachedCountries = new ArrayList<>(fallback);
            return cachedCountries;
        }
    }
}
