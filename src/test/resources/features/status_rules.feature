Feature: Status rules
  Each status allows some actions and must block all the others.

  Scenario Outline: <action> is allowed for <status>
    Given a product with status "<status>"
    When I <action> the product
    Then the action is accepted
    And the product status is "<new status>"

    Examples:
      | status               | action  | new status           |
      | Draft                | edit    | Draft                |
      | Draft                | submit  | Waiting for approval |
      | Draft                | delete  | Deleted              |
      | Waiting for approval | approve | Published            |
      | Waiting for approval | reject  | Rejected             |
      | Rejected             | edit    | Rejected             |
      | Rejected             | submit  | Waiting for approval |
      | Rejected             | delete  | Deleted              |
      | Published            | revise  | Waiting for approval |

  Scenario Outline: <action> is blocked for <status>
    Given a product with status "<status>"
    When I <action> the product
    Then the action is refused because of the status
    And the product status is "<status>"

    Examples:
      | status               | action  |
      | Draft                | approve |
      | Draft                | reject  |
      | Draft                | revise  |
      | Waiting for approval | edit    |
      | Waiting for approval | submit  |
      | Waiting for approval | revise  |
      | Waiting for approval | delete  |
      | Rejected             | approve |
      | Rejected             | reject  |
      | Rejected             | revise  |
      | Published            | edit    |
      | Published            | submit  |
      | Published            | approve |
      | Published            | reject  |
      | Published            | delete  |
