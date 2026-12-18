Feature: A product from draft to app
  The catalog is what customers see. It must match the approved request.

  Scenario: An approved product is shown to customers
    Given a product with status "Waiting for approval"
    And customers do not see the product
    When I approve the product
    Then the action is accepted
    And customers see "name" as "Blue mug"
    And customers see "price" as "50000"

  Scenario: A rejected product is fixed and submitted again
    Given a product with status "Rejected"
    And the reject reason is "Price is too high"
    When I edit the product and set "price" to "45000"
    And I submit the product
    And I approve the product
    Then the product status is "Published"
    And customers see "price" as "45000"
    And customers see "name" as "Blue mug"

  Scenario: A revision changes only the price
    Given a product with status "Published"
    When I revise the product and set "price" to "45000"
    And I approve the product
    Then customers see "price" as "45000"
    And customers see "name" as "Blue mug"
    And customers see "description" as "A mug for hot drinks"
    And customers see "endDate" as "2030-12-31"

  Scenario: Customers keep the old price until a revision is approved
    Given a product with status "Published"
    When I revise the product and set "price" to "45000"
    Then the product status is "Waiting for approval"
    And customers see "price" as "50000"
