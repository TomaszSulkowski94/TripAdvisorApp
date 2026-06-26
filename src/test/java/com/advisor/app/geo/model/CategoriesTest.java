package com.advisor.app.geo.model;

import org.junit.jupiter.api.Test;

import static com.advisor.app.geo.model.Categories.ACTIVITY;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CategoriesTest {

    @Test
    void getValue() {
        //given
        //when
        Categories activity = ACTIVITY;
        //then
        assertEquals("activity", ACTIVITY.getValue());
    }
}