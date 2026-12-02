package com.practicesoftwaretesting.config;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.ObjectMapperConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * Central API configuration: base URI, test credentials, Jackson ObjectMapper,
 * and reusable RestAssured RequestSpecification factories.
 */
public final class ApiConfig {

    public static final String BASE_URL = System.getProperty(
            "api.baseUrl", "https://api.practicesoftwaretesting.com");

    public static final String ADMIN_EMAIL = System.getProperty(
            "api.adminEmail", "admin@practicesoftwaretesting.com");
    public static final String ADMIN_PASSWORD = System.getProperty(
            "api.adminPassword", "welcome01");

    public static final String CUSTOMER_EMAIL = System.getProperty(
            "api.customerEmail", "customer@practicesoftwaretesting.com");
    public static final String CUSTOMER_PASSWORD = System.getProperty(
            "api.customerPassword", "welcome01");

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .setSerializationInclusion(JsonInclude.Include.NON_NULL);

    private ApiConfig() {
    }

    public static void initRestAssured() {
        RestAssured.baseURI = BASE_URL;
        RestAssured.config = RestAssuredConfig.config().objectMapperConfig(
                new ObjectMapperConfig().jackson2ObjectMapperFactory((cls, charset) -> OBJECT_MAPPER)
        );
    }

    public static ObjectMapper objectMapper() {
        return OBJECT_MAPPER;
    }

    public static RequestSpecification baseSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .build();
    }

    public static RequestSpecification authSpec(String token) {
        return new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addHeader("Authorization", "Bearer " + token)
                .build();
    }
}
