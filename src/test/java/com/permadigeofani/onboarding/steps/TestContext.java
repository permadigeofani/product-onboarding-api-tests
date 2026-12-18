package com.permadigeofani.onboarding.steps;

import com.permadigeofani.onboarding.client.ProductClient;
import io.restassured.response.Response;

/** Data shared by the steps of one scenario. Cucumber creates a new one each time. */
public class TestContext {
    final ProductClient client = new ProductClient();
    int productId;
    Response response;
}
