package com.permadigeofani.onboarding.steps;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;

public class UploadSteps {
    private final TestContext context;

    public UploadSteps(TestContext context) {
        this.context = context;
    }

    @When("I upload this CSV file")
    public void iUploadThisCsvFile(String csv) {
        context.response = context.client.upload("text/csv", csv);
    }

    @When("I upload a file of type {string}")
    public void iUploadAFileOfType(String contentType) {
        context.response = context.client.upload(contentType, "not a table");
    }

    @Then("the upload result is {string} with {int} products created")
    public void theUploadResultIs(String result, int created) {
        context.response.then().statusCode(200);
        assertEquals(context.response.path("result"), result);
        List<Integer> ids = context.response.path("createdIds");
        assertEquals(ids.size(), created);
        for (int id : ids) {
            assertEquals(context.client.get(id).path("status"), "DRAFT");
        }
    }

    @And("row {int} is reported because of {string}")
    public void rowIsReportedBecauseOf(int row, String field) {
        List<Map<String, Object>> errors = context.response.path("errors");
        assertEquals(errors.size(), 1, "Number of reported rows");
        assertEquals(errors.get(0).get("row"), row);
        assertEquals(errors.get(0).get("field"), field);
    }

    @And("created product {int} has the name {string} and price {int}")
    public void createdProductHas(int position, String name, int price) {
        List<Integer> ids = context.response.path("createdIds");
        var product = context.client.get(ids.get(position - 1));
        assertEquals(product.path("name"), name);
        assertEquals((int) product.path("price"), price);
    }

    @Then("the file is refused with status {int}")
    public void theFileIsRefused(int status) {
        context.response.then().statusCode(status);
    }
}
