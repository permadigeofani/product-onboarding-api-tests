package com.permadigeofani.onboarding.steps;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class ProductSteps {
    private static final List<String> CHANNELS = List.of("app", "website");
    private static final List<String> NUMBERS = List.of("price", "quotaGb", "validityDays");
    private static final Map<String, Object> VALID_PRODUCT = Map.of(
            "name", "Weekend Data",
            "description", "Extra data for the weekend",
            "price", 50000,
            "quotaGb", 10,
            "validityDays", 7,
            "channels", CHANNELS,
            "startDate", "2030-01-01",
            "endDate", "2030-12-31");

    private final TestContext context;

    public ProductSteps(TestContext context) {
        this.context = context;
    }

    @Given("a product with status {string}")
    public void aProductWithStatus(String status) {
        context.productId = created(context.client.create(VALID_PRODUCT));
        switch (status) {
            case "Draft" -> { }
            case "Waiting for approval" -> prepare("submit");
            case "Rejected" -> {
                prepare("submit");
                prepare("reject");
            }
            case "Published" -> {
                prepare("submit");
                prepare("approve");
            }
            default -> throw new IllegalArgumentException("Unknown status: " + status);
        }
        theProductStatusIs(status);
    }

    @Given("a draft where {string} is {string}")
    public void aDraftWhereFieldIs(String field, String value) {
        Map<String, Object> product = new HashMap<>(VALID_PRODUCT);
        product.put(field, toJsonValue(field, value));
        context.productId = created(context.client.create(product));
    }

    @When("I {word} the product")
    public void iActOnTheProduct(String action) {
        context.response = perform(action);
    }

    @When("I reject the product without a reason")
    public void iRejectWithoutAReason() {
        context.response = context.client.act(context.productId, "reject", Map.of());
    }

    @When("I {word} the product and set {string} to {string}")
    public void iChangeAField(String action, String field, String value) {
        Map<String, Object> changes = Map.of(field, toJsonValue(field, value));
        context.response = action.equals("edit")
                ? context.client.edit(context.productId, changes)
                : context.client.act(context.productId, action, changes);
        assertEquals(context.response.statusCode(), 200, context.response.asString());
    }

    @Then("the action is accepted")
    public void theActionIsAccepted() {
        int code = context.response.statusCode();
        assertTrue(code == 200 || code == 204, "Expected 200 or 204 but got " + code + ": " + context.response.asString());
    }

    @Then("the action is refused because of the status")
    public void theActionIsRefused() {
        context.response.then().statusCode(409);
        assertTrue(context.response.path("message").toString().contains("is not allowed for status"));
    }

    @Then("the request is refused because of {string}")
    public void theRequestIsRefusedBecauseOf(String field) {
        context.response.then().statusCode(422);
        assertEquals(context.response.path("field"), field);
    }

    @And("the product status is {string}")
    public void theProductStatusIs(String status) {
        Response product = context.client.get(context.productId);
        if (status.equals("Deleted")) {
            product.then().statusCode(404);
            return;
        }
        product.then().statusCode(200);
        assertEquals(product.path("status"), status.toUpperCase().replace(' ', '_'));
    }

    @And("the reject reason is {string}")
    public void theRejectReasonIs(String reason) {
        assertEquals(context.client.get(context.productId).path("rejectReason"), reason);
    }

    @And("customers see {string} as {string}")
    public void customersSee(String field, String value) {
        for (String channel : CHANNELS) {
            Response product = context.client.getFromCatalog(channel, context.productId);
            product.then().statusCode(200);
            assertEquals(product.path(field), toJsonValue(field, value), field + " in channel " + channel);
        }
    }

    @And("the product is sold in the {string}")
    public void theProductIsSoldIn(String channel) {
        context.client.getFromCatalog(channel, context.productId).then().statusCode(200);
    }

    @And("the product is not sold in the {string}")
    public void theProductIsNotSoldIn(String channel) {
        context.client.getFromCatalog(channel, context.productId).then().statusCode(404);
    }

    @And("customers do not see the product")
    public void customersDoNotSeeTheProduct() {
        CHANNELS.forEach(this::theProductIsNotSoldIn);
    }

    private Response perform(String action) {
        return switch (action) {
            case "edit" -> context.client.edit(context.productId, Map.of("price", 45000));
            case "delete" -> context.client.delete(context.productId);
            case "revise" -> context.client.act(context.productId, action, Map.of("price", 45000));
            case "reject" -> context.client.act(context.productId, action, Map.of("reason", "Price is too high"));
            default -> context.client.act(context.productId, action, Map.of());
        };
    }

    private void prepare(String action) {
        perform(action).then().statusCode(200);
    }

    private static int created(Response response) {
        response.then().statusCode(201);
        return response.path("id");
    }

    private static Object toJsonValue(String field, String value) {
        if (NUMBERS.contains(field) && value.matches("-?\\d+")) {
            return Integer.valueOf(value);
        }
        return field.equals("channels") && !value.isEmpty() ? List.of(value) : value;
    }
}
