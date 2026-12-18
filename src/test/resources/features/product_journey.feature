Feature: A data package from draft to app
  Customers see the package in the app and on the website. Both must match the approved request.

  Scenario: An approved product is shown to customers
    Given a product with status "Waiting for approval"
    And customers do not see the product
    When I approve the product
    Then the action is accepted
    And customers see "name" as "Weekend Data"
    And customers see "price" as "50000"
    And customers see "quotaGb" as "10"
    And customers see "validityDays" as "7"

  Scenario: A rejected product is fixed and submitted again
    Given a product with status "Rejected"
    And the reject reason is "Price is too high"
    When I edit the product and set "price" to "45000"
    And I submit the product
    And I approve the product
    Then the product status is "Published"
    And customers see "price" as "45000"
    And customers see "name" as "Weekend Data"

  Scenario: A revision changes only the price
    Given a product with status "Published"
    When I revise the product and set "price" to "45000"
    And I approve the product
    Then customers see "price" as "45000"
    And customers see "name" as "Weekend Data"
    And customers see "description" as "Extra data for the weekend"
    And customers see "quotaGb" as "10"
    And customers see "validityDays" as "7"
    And customers see "endDate" as "2030-12-31"

  Scenario: A package is removed from one channel
    Given a product with status "Published"
    When I revise the product and set "channels" to "app"
    And I approve the product
    Then the product is sold in the "app"
    And the product is not sold in the "website"

  Scenario: Customers keep the old price until a revision is approved
    Given a product with status "Published"
    When I revise the product and set "price" to "45000"
    Then the product status is "Waiting for approval"
    And customers see "price" as "50000"
