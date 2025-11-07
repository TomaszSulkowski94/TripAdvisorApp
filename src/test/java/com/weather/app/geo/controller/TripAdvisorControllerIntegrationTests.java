package com.weather.app.geo.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class TripAdvisorControllerIntegrationTests {

    private static final String LOCALHOST = "http://localhost:";
    private static final String LOCALIZATION_PATH = "/advices";

    @LocalServerPort
    public int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void getCustomAdvicesShouldPass() {
        //given
        String url = LOCALHOST + port + LOCALIZATION_PATH + "/custom?size=2&categories=catering.restaurant&lat=52.2297&lon=21.0122&radius=1000";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertEquals("[{\"name\":\"Mokotowska 69\",\"city\":\"Warsaw\",\"postCode\":\"00-530\",\"suburb\":\"Midtown\",\"cityBlock\":\"Krucza\",\"street\":\"Mokotowska\",\"houseNumber\":\"69\",\"longitude\":21.022181283845583,\"latitude\":52.2272677,\"formattedAddress\":\"Mokotowska 69, 00-530 Warsaw, Poland\",\"phone\":\"+48 22 628 73 84;+48 22 627 20 33\",\"amenity\":null,\"cuisine\":null,\"website\":\"https://mokotowska69.pl/\",\"coordinates\":[21.022181283845583,52.22726769910071]},{\"name\":\"Aioli\",\"city\":\"Warsaw\",\"postCode\":\"00-052\",\"suburb\":\"Midtown\",\"cityBlock\":null,\"street\":\"Świętokrzyska\",\"houseNumber\":\"18\",\"longitude\":21.011963,\"latitude\":52.2361657,\"formattedAddress\":\"Aioli, Świętokrzyska 18, 00-052 Warsaw, Poland\",\"phone\":\"+48 518 819 302\",\"amenity\":null,\"cuisine\":null,\"website\":\"http://aioli.com.pl/\",\"coordinates\":[21.011963,52.23616569910017]}]", response.getBody());
    }

    @Test
    void getGoodWeatherAdvicesShouldPass() {
        //given
        String url = LOCALHOST + port + LOCALIZATION_PATH + "/good-conditions?size=2&&lat=52.2297&lon=21.0122&radius=1000";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertEquals("[{\"name\":\"Ministerstwo Finansów\",\"city\":\"Warsaw\",\"postCode\":\"00-916\",\"suburb\":\"Midtown\",\"cityBlock\":null,\"street\":\"Świętokrzyska\",\"houseNumber\":\"12\",\"longitude\":21.016469889993374,\"latitude\":52.23780265,\"formattedAddress\":\"Ministry of Finance, Świętokrzyska 12, 00-916 Warsaw, Poland\",\"phone\":\"+48 22 250 01 21\",\"amenity\":null,\"cuisine\":null,\"website\":\"https://www.gov.pl/web/finanse\",\"coordinates\":[21.016469889993378,52.23780264910007]},{\"name\":\"Ambasada Szwajcarii\",\"city\":\"Warsaw\",\"postCode\":\"00-540\",\"suburb\":\"Midtown\",\"cityBlock\":null,\"street\":\"Aleje Ujazdowskie\",\"houseNumber\":\"27\",\"longitude\":21.023420737017183,\"latitude\":52.224049699999995,\"formattedAddress\":\"Embassy of Switzerland, Aleje Ujazdowskie 27, 00-540 Warsaw, Poland\",\"phone\":\"+48 22 628 04 81\",\"amenity\":null,\"cuisine\":null,\"website\":\"https://www.eda.admin.ch/warsaw\",\"coordinates\":[21.023420737017183,52.22404969910092]}]", response.getBody());
    }

    @Test
    void getBadWeatherAdvicesShouldPass() {
        //given
        String url = LOCALHOST + port + LOCALIZATION_PATH + "/bad-conditions?size=2&&lat=52.2297&lon=21.0122&radius=1000";
        //when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        //then
        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertEquals("[{\"name\":\"Ministerstwo Finansów\",\"city\":\"Warsaw\",\"postCode\":\"00-916\",\"suburb\":\"Midtown\",\"cityBlock\":null,\"street\":\"Świętokrzyska\",\"houseNumber\":\"12\",\"longitude\":21.016469889993374,\"latitude\":52.23780265,\"formattedAddress\":\"Ministry of Finance, Świętokrzyska 12, 00-916 Warsaw, Poland\",\"phone\":\"+48 22 250 01 21\",\"amenity\":null,\"cuisine\":null,\"website\":\"https://www.gov.pl/web/finanse\",\"coordinates\":[21.016469889993378,52.23780264910007]},{\"name\":\"Ambasada Szwajcarii\",\"city\":\"Warsaw\",\"postCode\":\"00-540\",\"suburb\":\"Midtown\",\"cityBlock\":null,\"street\":\"Aleje Ujazdowskie\",\"houseNumber\":\"27\",\"longitude\":21.023420737017183,\"latitude\":52.224049699999995,\"formattedAddress\":\"Embassy of Switzerland, Aleje Ujazdowskie 27, 00-540 Warsaw, Poland\",\"phone\":\"+48 22 628 04 81\",\"amenity\":null,\"cuisine\":null,\"website\":\"https://www.eda.admin.ch/warsaw\",\"coordinates\":[21.023420737017183,52.22404969910092]}]", response.getBody());
    }
}
