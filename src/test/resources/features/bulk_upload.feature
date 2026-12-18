Feature: Bulk upload of data packages
  Valid rows become drafts. Invalid rows are reported and do not stop the others.

  Scenario: All rows are valid
    When I upload this CSV file
      """
      name,price,quotaGb,validityDays,channels,startDate,endDate
      Morning Data,40000,5,7,app|website,2030-01-01,2030-12-31
      Night Data,45000,8,7,app,2030-01-01,2030-12-31
      """
    Then the upload result is "SUCCESS" with 2 products created
    And created product 1 has the name "Morning Data" and price 40000
    And created product 2 has the name "Night Data" and price 45000

  Scenario Outline: An invalid row between two valid rows is reported: <case>
    When I upload this CSV file
      """
      name,price,quotaGb,validityDays,channels,startDate,endDate
      Morning Data,40000,5,7,app|website,2030-01-01,2030-12-31
      <row>
      Night Data,45000,8,7,app,2030-01-01,2030-12-31
      """
    Then the upload result is "PARTIAL" with 2 products created
    And row 2 is reported because of "<field>"

    Examples:
      | case              | row                                                | field        |
      | empty price       | Weekend Data,,10,7,app,2030-01-01,2030-12-31       | price        |
      | letters as price  | Weekend Data,abc,10,7,app,2030-01-01,2030-12-31    | price        |
      | zero quota        | Weekend Data,50000,0,7,app,2030-01-01,2030-12-31   | quotaGb      |
      | unknown channel   | Weekend Data,50000,10,7,kiosk,2030-01-01,2030-12-31 | channels     |
      | empty name        | ,50000,10,7,app,2030-01-01,2030-12-31              | name         |
      | end before start  | Weekend Data,50000,10,7,app,2030-12-31,2030-01-01  | endDate      |
      | duplicate package | Morning Data,50000,10,7,app,2030-01-01,2030-12-31  | name         |

  Scenario: A renamed column is named in the message
    When I upload this CSV file
      """
      name,cost,quotaGb,validityDays,channels,startDate,endDate
      Morning Data,40000,5,7,app|website,2030-01-01,2030-12-31
      """
    Then the request is refused because of "price"

  Scenario: A PDF is refused
    When I upload a file of type "application/pdf"
    Then the file is refused with status 415
