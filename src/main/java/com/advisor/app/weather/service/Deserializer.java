package com.advisor.app.weather.service;

public interface Deserializer<T> {

    public T deserialize(String json);
}
