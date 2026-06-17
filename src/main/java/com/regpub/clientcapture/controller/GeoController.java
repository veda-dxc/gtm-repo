package com.regpub.clientcapture.controller;

import com.regpub.clientcapture.service.GeoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/geo")
public class GeoController {

    private final GeoService geoService;

    public GeoController(GeoService geoService) {
        this.geoService = geoService;
    }

    @GetMapping("/countries")
    public List<String> countries(@RequestParam String query) {
        return geoService.searchCountries(query);
    }

    @GetMapping("/states")
    public List<String> states(@RequestParam String country) {
        return geoService.getStates(country);
    }
}
