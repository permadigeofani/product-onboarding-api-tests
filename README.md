# Product onboarding API tests

[![API tests](https://github.com/permadigeofani/product-onboarding-api-tests/actions/workflows/tests.yml/badge.svg)](https://github.com/permadigeofani/product-onboarding-api-tests/actions/workflows/tests.yml)

API tests for the approval workflow and bulk upload of mobile data packages, built with Java, REST Assured, Cucumber and TestNG.

This is a demo project. It tests a small API for an invented mobile operator, which is included here and starts by itself. The fields, rules and data are made up. They do not come from or describe a client system. The test design is explained in my [QA case studies](https://github.com/permadigeofani/qa-case-studies).

## Run the tests

You need Java 17 and Maven. No account, database or other service is needed.

```bash
mvn test
```

Open `target/cucumber-report.html` to see the result of every scenario.

## What is covered

| Feature | Checks |
|---|---|
| [Status rules](src/test/resources/features/status_rules.feature) | All 24 pairs of status and action: 9 allowed, 15 blocked |
| [Product journey](src/test/resources/features/product_journey.feature) | Approve, reject and resubmit, revise, and what customers see in each sales channel |
| [Validation](src/test/resources/features/validation.feature) | Empty, wrong and boundary values for price, quota, validity, channel and dates |
| [Bulk upload](src/test/resources/features/bulk_upload.feature) | Valid files, one bad row, renamed column, wrong file type |

## See the tests catch a defect

The demo API can start with a defect from the case study: revising the price clears the package description.

```bash
mvn test -Dbug=true
```

The scenario "A revision changes only the price" should fail, and the report shows the missing description.

## Project structure

```text
src/main/java/.../server      Demo API
src/test/java/.../client      REST Assured calls
src/test/java/.../steps       Step definitions
src/test/resources/features   Cucumber scenarios
```

## The API

| Request | Purpose |
|---|---|
| `POST /products` | Create a draft |
| `GET /products/{id}` | Read a product and its status |
| `PUT /products/{id}` | Edit a draft or rejected product |
| `POST /products/{id}/{action}` | Submit, approve, reject or revise |
| `DELETE /products/{id}` | Delete a draft or rejected product |
| `POST /products/upload` | Upload a CSV file |
| `GET /catalog/{channel}/{id}` | Read what customers see in the app or on the website |
