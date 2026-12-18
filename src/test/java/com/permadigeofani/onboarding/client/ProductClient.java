package com.permadigeofani.onboarding.client;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

/** All calls to the product API, so the steps never build a URL themselves. */
public class ProductClient {

    public Response create(Map<String, Object> product) {
        return given().contentType(ContentType.JSON).body(product).post("/products");
    }

    public Response get(int id) {
        return given().get("/products/{id}", id);
    }

    public Response getFromCatalog(String channel, int id) {
        return given().get("/catalog/{channel}/{id}", channel, id);
    }

    public Response edit(int id, Map<String, Object> changes) {
        return given().contentType(ContentType.JSON).body(changes).put("/products/{id}", id);
    }

    public Response delete(int id) {
        return given().delete("/products/{id}", id);
    }

    /** Runs submit, approve, reject or revise. */
    public Response act(int id, String action, Map<String, Object> body) {
        return given().contentType(ContentType.JSON).body(body).post("/products/{id}/{action}", id, action);
    }

    public Response upload(String contentType, String file) {
        return given().contentType(contentType).body(file.getBytes()).post("/products/upload");
    }
}
