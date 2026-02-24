Feature: FreeListing on Sulekha

  @Listing
  Scenario: Verify error message on invalid number registration
    Given I load listing test data "TC_LISTING_01"
    When I click on "List Your Business"
    And I enter an invalid mobile number
    And I click on send otp
    Then I capture the error message