package com.advisor.app.geo.model;

public enum Categories {
    ACTIVITY("activity"),
    CATERING("catering"),
    COMMERCIAL("commercial"),
    EMERGENCY("emergency"),
    ENTERTAINMENT("entertainment"),
    HEALTHCARE("healthcare"),
    HERITAGE("heritage"),
    LEISURE("leisure"),
    MAN_MADE("man_made"),
    NATURAL("natural"),
    NATIONAL_PARK("national_park"),
    PARKING("parking"),
    RENTAL("rental"),
    TOURISM("tourism"),
    RELIGION("religion"),
    BEACH("beach");

    private final String value;

    Categories(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }


}
