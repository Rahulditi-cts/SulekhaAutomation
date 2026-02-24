Feature: Sulekha Transport Service Search

  @Transport
  Scenario: Find highly rated Car Transport services in Chennai
    Given I load transport test data "TC_TRANSPORT_01"
    When I select city from excel
    Then I search service from excel
    And I sort results from excel
    Then I capture top services from excel thresholds