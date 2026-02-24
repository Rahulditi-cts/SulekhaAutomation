Feature: Searching Gym Services

  @Gym
  Scenario: Capture the Response Time and Recently Enquired Users for Top Gym Listing
    Given I load gym test data "TC_GYM_01"
    When I select gym city from excel
    And I search gym service from excel
    And I sort gym results from excel
    Then I capture the response time and num of recently enquired users from the top result