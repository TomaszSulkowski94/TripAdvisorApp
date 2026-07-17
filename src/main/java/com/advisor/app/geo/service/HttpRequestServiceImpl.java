package com.advisor.app.geo.service;

import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Slf4j
@Service
@NoArgsConstructor
public class HttpRequestServiceImpl implements HttpRequestService {


    @Override
    public String sendRequest(String apiUrl, String urlPath, MultiValueMap<String, String> queryParams) {
        log.debug("Creating web client");
        WebClient webClient = WebClient.create(apiUrl);
        try {
            log.debug("Sending request");

            String responseJson = webClient.get()
                    .uri(uriBuilder -> uriBuilder.path(urlPath).queryParams(queryParams).build())
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            log.debug("Response {}", responseJson);
            return responseJson;
        } catch (WebClientResponseException e) {
            log.error("Error occurred during sending request to API {} {} {}", apiUrl, e.getStatusCode(), e.getResponseBodyAsString());
            throw e;
        }
    }
}
