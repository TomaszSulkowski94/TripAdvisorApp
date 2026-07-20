package com.advisor.app.geo.service;

import okhttp3.HttpUrl;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class HttpRequestServiceTest {

    private MockWebServer mockWebServer;
    private HttpRequestService service;

    @BeforeEach
    void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
        service = new HttpRequestServiceImpl();

    }

    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }


    @Test
    void sendRequestWithLocalizationShouldPass() throws InterruptedException {
        //given
        String url = mockWebServer.url("/").toString();
        Map<String, String> queryParams = new LinkedHashMap<>();
        queryParams.put("name", "Katowice");
        queryParams.put("count", "1");
        queryParams.put("country", "Polska");
        queryParams.put("language", "pl");
        MultiValueMap<String, String> objectObjectMultiValueMap = MultiValueMap.fromSingleValue(queryParams);
        String sampleResponse = """
                {
                    "results": [
                        {
                            "id": 3096472,
                            "name": "Katowice",
                            "latitude": 50.2597,
                            "longitude": 19.02173,
                            "elevation": 276.0,
                            "feature_code": "PPLA",
                            "country_code": "PL",
                            "admin1_id": 3337497,
                            "admin2_id": 7530792,
                            "admin3_id": 7532033,
                            "timezone": "Europe/Warsaw",
                            "population": 286960,
                            "country_id": 798544,
                            "country": "Polska",
                            "admin1": "Województwo śląskie",
                            "admin2": "Katowice",
                            "admin3": "Katowice"
                        }
                    ],
                    "generationtime_ms": 0.4388094
                }
                """;
        mockWebServer.enqueue(
                new MockResponse()
                        .setResponseCode(200)
                        .setBody(sampleResponse)
        );
        //when
        String response = service.sendRequest(url, "/v1/search", objectObjectMultiValueMap);
        //then
        assertEquals(sampleResponse, response);

        RecordedRequest recordedRequest = mockWebServer.takeRequest(1, TimeUnit.SECONDS);
        assertNotNull(recordedRequest);
        assertEquals("GET", recordedRequest.getMethod());
        assertEquals("/v1/search?name=Katowice&count=1&country=Polska&language=pl", recordedRequest.getPath());

        HttpUrl recordedUrl = recordedRequest.getRequestUrl();
        assertNotNull(recordedUrl);
        assertEquals("Katowice", recordedUrl.queryParameter("name"));
        assertEquals("1", recordedUrl.queryParameter("count"));
        assertEquals("Polska", recordedUrl.queryParameter("country"));
        assertEquals("pl", recordedUrl.queryParameter("language"));
    }

    @Test
    void sendRequestWithLocalizationWhichNotExistShouldPassWith200() throws InterruptedException {
        //given
        String url = mockWebServer.url("/").toString();
        Map<String, String> queryParams = new LinkedHashMap<>();
        queryParams.put("name", "xxx");
        queryParams.put("count", "1");
        queryParams.put("country", "Polska");
        queryParams.put("language", "pl");
        MultiValueMap<String, String> objectObjectMultiValueMap = MultiValueMap.fromSingleValue(queryParams);
        String sampleResponse = """
                {
                                  "generationtime_ms": 0.08833408
                }
                """;
        mockWebServer.enqueue(
                new MockResponse()
                        .setResponseCode(200)
                        .setBody(sampleResponse)
        );
        //when
        String response = service.sendRequest(url, "/v1/search", objectObjectMultiValueMap);
        //then
        assertEquals(sampleResponse, response);

        RecordedRequest recordedRequest = mockWebServer.takeRequest(1, TimeUnit.SECONDS);
        assertNotNull(recordedRequest);
        assertEquals("GET", recordedRequest.getMethod());
        assertEquals("/v1/search?name=xxx&count=1&country=Polska&language=pl", recordedRequest.getPath());

        HttpUrl recordedUrl = recordedRequest.getRequestUrl();
        assertNotNull(recordedUrl);
        assertEquals("xxx", recordedUrl.queryParameter("name"));
        assertEquals("1", recordedUrl.queryParameter("count"));
        assertEquals("Polska", recordedUrl.queryParameter("country"));
        assertEquals("pl", recordedUrl.queryParameter("language"));
    }

    @Test
    void sendRequestWithMissingParameterShouldPassWith400() throws InterruptedException {
        //given
        String url = mockWebServer.url("/").toString();
        MultiValueMap<String, String> objectObjectMultiValueMap = MultiValueMap.fromSingleValue(Map.of("count", "1", "country", "Polska", "language", "pl"));
        String sampleResponse = """
                {
                    "error": true,
                    "reason": "No value found (expected type 'String') at path 'name'. No String was found at 'name'."
                }
                """;
        mockWebServer.enqueue(
                new MockResponse()
                        .setResponseCode(400)
                        .setBody(sampleResponse)
        );
        //when
        WebClientResponseException webClientResponseException = assertThrows(WebClientResponseException.class, () -> service.sendRequest(url, "/v1/search", objectObjectMultiValueMap));

        //then
        assertEquals(HttpStatus.BAD_REQUEST, webClientResponseException.getStatusCode());
        assertThat(webClientResponseException.getResponseBodyAsString()).isEqualToIgnoringWhitespace(sampleResponse);

        RecordedRequest recordedRequest = mockWebServer.takeRequest(1, TimeUnit.SECONDS);
        assertNotNull(recordedRequest);
        assertEquals("GET", recordedRequest.getMethod());

        HttpUrl recordedUrl = recordedRequest.getRequestUrl();
        assertNotNull(recordedUrl);
        assertEquals("1", recordedUrl.queryParameter("count"));
        assertEquals("Polska", recordedUrl.queryParameter("country"));
        assertEquals("pl", recordedUrl.queryParameter("language"));
    }
}