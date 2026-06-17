package com.regpub.clientcapture.service;

import java.util.List;

public interface GeoService {
    List<String> searchCountries(String query);
    List<String> getStates(String country);
}
