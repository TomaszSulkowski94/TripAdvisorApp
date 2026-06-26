package com.advisor.app.geo.service;

import com.advisor.app.geo.model.TripAdvice;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TripAdvisorDeserializerTest {

    private TripAdvisorDeserializer tripAdvisorDeserializer;


    @Test
    void parseResponseShouldPass() {
        //given
        String json = """
                {"type":"FeatureCollection","features":[{"type":"Feature","properties":{"name":"Mokotowska 69","country":"Poland","country_code":"pl","state":"Masovian Voivodeship","city":"Warsaw","postcode":"00-530","suburb":"Midtown","quarter":"Śródmieście Południowe","city_block":"Krucza","street":"Mokotowska","housenumber":"69","iso3166_2":"PL-14","lon":21.022181283845583,"lat":52.2272677,"formatted":"Mokotowska 69, 00-530 Warsaw, Poland","address_line1":"Mokotowska 69","address_line2":"00-530 Warsaw, Poland","categories":["building","building.catering","building.commercial","catering","catering.restaurant"],"details":["details","details.building","details.catering","details.contact","details.facilities"],"datasource":{"sourcename":"openstreetmap","attribution":"© OpenStreetMap contributors","license":"Open Database License","url":"https://www.openstreetmap.org/copyright","raw":{"name":"Mokotowska 69","email":"restauracja@mokotowska69.pl","phone":"+48 22 628 73 84;+48 22 627 20 33","osm_id":33760220,"amenity":"restaurant","website":"https://mokotowska69.pl/","building":"retail","osm_type":"w","addr:city":"Warszawa","check_date":"2022-07-22","roof:shape":"flat","wheelchair":"no","addr:street":"Mokotowska","addr:postcode":"00-530","opening_hours":"Mo-Sa 12:00-23:00; Su 12:00-22:00","building:levels":1,"outdoor_seating":"yes","addr:housenumber":69}},"website":"https://mokotowska69.pl/","opening_hours":"Mo-Sa 12:00-23:00; Su 12:00-22:00","contact":{"phone":"+48 22 628 73 84;+48 22 627 20 33","email":"restauracja@mokotowska69.pl"},"facilities":{"wheelchair":false,"outdoor_seating":true},"building":{"levels":1,"type":"retail","roof":{"shape":"flat"}},"place_id":"5138b330acad053540599089a31b171d4a40f00102f901dc2303020000000092030d4d6f6b6f746f77736b61203639"},"geometry":{"type":"Point","coordinates":[21.022181283845583,52.22726769910071]}}]}
                """;
        //when
        List<TripAdvice> tripAdvices = new TripAdvisorDeserializer().parseResponse(json);
        //then
        assertEquals(1, tripAdvices.size());
        assertEquals("Mokotowska 69", tripAdvices.getFirst().getName());
        assertEquals("Warsaw", tripAdvices.getFirst().getCity());
        assertEquals("Krucza", tripAdvices.getFirst().getCityBlock());
        assertEquals("Mokotowska", tripAdvices.getFirst().getStreet());
        assertEquals("69", tripAdvices.getFirst().getHouseNumber());
    }
}