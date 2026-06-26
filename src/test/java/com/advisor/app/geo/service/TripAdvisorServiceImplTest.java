package com.advisor.app.geo.service;

import com.advisor.app.geo.model.TripAdvice;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.mockito.MockitoAnnotations.openMocks;

@SpringBootTest
@ActiveProfiles("test")
class TripAdvisorServiceImplTest {

    private AutoCloseable mocks;

    @Value("${geoapify.api.key}")
    private String apiKey;

    @MockitoBean
    private TripAdvisorDeserializer tripAdvisorDeserializer;

    @Autowired
    private TripAdvisorServiceImpl tripAdvisorService;

    @BeforeEach
    void setUp() {
        mocks = openMocks(this);
        tripAdvisorService = new TripAdvisorServiceImpl(tripAdvisorDeserializer);
    }

    @AfterEach
    void tearDown() throws Exception {
        mocks.close();
    }

    @Test
    void getCustomAdvicesShouldPass() {
        //given
        //when
        ReflectionTestUtils.setField(tripAdvisorService, "apiKey", apiKey);
        when(tripAdvisorDeserializer.parseResponse(anyString())).thenReturn(prepareCustomExpectedResults());
        List<TripAdvice> catering = tripAdvisorService.getCustomAdvices("catering", 52.2297, 21.0122, 2000, 2);
        //then
        assertEquals(2, catering.size());
    }

    @Test
    void getCustomAdvicesWithoutCategoryShouldFail() {
        //given
        //when
        //then
        assertThrows(NullPointerException.class, () -> tripAdvisorService.getCustomAdvices("", 52.2297, 21.0122, 2000, 2));
    }

    @Test
    void getBadWeatherAdvices() {
        //given
        //when
        ReflectionTestUtils.setField(tripAdvisorService, "apiKey", apiKey);
        when(tripAdvisorDeserializer.parseResponse(anyString())).thenReturn(prepareCustomExpectedResults());
        List<TripAdvice> catering = tripAdvisorService.getBadWeatherAdvices(52.2297, 21.0122, 2000, 2);
        //then
        assertEquals(2, catering.size());
    }

    @Test
    void getGoodWeatherAdvices() {
        //given
        //when
        ReflectionTestUtils.setField(tripAdvisorService, "apiKey", apiKey);
        when(tripAdvisorDeserializer.parseResponse(anyString())).thenReturn(prepareCustomExpectedResults());
        List<TripAdvice> catering = tripAdvisorService.getGoodWeatherAdvices(52.2297, 21.0122, 2000, 2);
        //then
        assertEquals(2, catering.size());
    }

    @Test
    void getGoodWeatherAdvicesWithRadiusZeroShouldUseDefaultValue() {
        //given
        //when
        ReflectionTestUtils.setField(tripAdvisorService, "apiKey", apiKey);
        when(tripAdvisorDeserializer.parseResponse(anyString())).thenReturn(prepareCustomExpectedResults());
        List<TripAdvice> catering = tripAdvisorService.getGoodWeatherAdvices(52.2297, 21.0122, 0, 2);
        //then
        assertEquals(2, catering.size());
    }

    private List<TripAdvice> prepareCustomExpectedResults() {
        TripAdvice advice1 = TripAdvice.builder()
                .name("Mokotowska 69")
                .city("Warsaw")
                .postCode("00-530")
                .suburb("Midtown")
                .cityBlock("Krucza")
                .street("Mokotowska")
                .houseNumber("69")
                .longitude(21.022181283845583)
                .latitude(52.2272677)
                .formattedAddress("Mokotowska 69, 00-530 Warsaw, Poland")
                .phone("+48 22 628 73 84;+48 22 627 20 33")
                .amenity(null)
                .cuisine(null)
                .website("https://mokotowska69.pl/")
                .coordinates(new double[]{21.022181283845583, 52.22726769910071})
                .build();


        TripAdvice advice2 = TripAdvice.builder()
                .name("Aioli")
                .city("Warsaw")
                .postCode("00-052")
                .suburb("Midtown")
                .cityBlock(null)
                .street("Świętokrzyska")
                .houseNumber("18")
                .longitude(21.011963)
                .latitude(52.2361657)
                .formattedAddress("Aioli, Świętokrzyska 18, 00-052 Warsaw, Poland")
                .phone("+48 518 819 302")
                .amenity(null)
                .cuisine(null)
                .website("http://aioli.com.pl/")
                .coordinates(new double[]{21.011963, 52.23616569910017})
                .build();

        return List.of(advice1, advice2);
    }

}