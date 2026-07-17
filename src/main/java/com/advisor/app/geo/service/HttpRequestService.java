package com.advisor.app.geo.service;

import org.springframework.util.MultiValueMap;

public interface HttpRequestService {

    String sendRequest(String apiUrl, String urlPath, MultiValueMap<String, String> queryParams);
}
