Feature: Validation on submit

  Scenario Outline: A draft with <field> "<value>" cannot be submitted
    Given a draft where "<field>" is "<value>"
    When I submit the product
    Then the request is refused because of "<field>"
    And the product status is "Draft"

    Examples:
      | field        | value      |
      | name         |            |
      | price        |            |
      | price        | abc        |
      | price        | 0          |
      | price        | -1         |
      | quotaGb      | 0          |
      | validityDays | 0          |
      | channels     |            |
      | channels     | kiosk      |
      | startDate    | 31-01-2030 |
      | endDate      | 2029-12-31 |

  Scenario: A product can start and end on the same day
    Given a draft where "endDate" is "2030-01-01"
    When I submit the product
    Then the action is accepted

  Scenario: A rejection needs a reason
    Given a product with status "Waiting for approval"
    When I reject the product without a reason
    Then the request is refused because of "reason"
    And the product status is "Waiting for approval"
