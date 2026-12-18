Feature: Bulk upload
  Valid rows become drafts. Invalid rows are reported and do not stop the others.

  Scenario: All rows are valid
    When I upload this CSV file
      """
      name,price,startDate,endDate
      Red mug,40000,2030-01-01,2030-12-31
      Green mug,45000,2030-01-01,2030-12-31
      """
    Then the upload result is "SUCCESS" with 2 products created
    And created product 1 has the name "Red mug" and price 40000
    And created product 2 has the name "Green mug" and price 45000

  Scenario Outline: An invalid row between two valid rows is reported: <case>
    When I upload this CSV file
      """
      name,price,startDate,endDate
      Red mug,40000,2030-01-01,2030-12-31
      <row>
      Green mug,45000,2030-01-01,2030-12-31
      """
    Then the upload result is "PARTIAL" with 2 products created
    And row 2 is reported because of "<field>"

    Examples:
      | case              | row                                  | field   |
      | empty price       | Blue mug,,2030-01-01,2030-12-31      | price   |
      | letters as price  | Blue mug,abc,2030-01-01,2030-12-31   | price   |
      | empty name        | ,50000,2030-01-01,2030-12-31         | name    |
      | end before start  | Blue mug,50000,2030-12-31,2030-01-01 | endDate |
      | duplicate product | Red mug,50000,2030-01-01,2030-12-31  | name    |

  Scenario: A renamed column is named in the message
    When I upload this CSV file
      """
      name,cost,startDate,endDate
      Red mug,40000,2030-01-01,2030-12-31
      """
    Then the request is refused because of "price"

  Scenario: A PDF is refused
    When I upload a file of type "application/pdf"
    Then the file is refused with status 415
