Feature: POST: Automated NW AIDA API Testing...
Description: POST: The purpose of this feature is to test some NW AIDA API.
  
    
    Scenario Outline: POST: Running the plan and verifing the status...
    
    Given I want to set plan URL as "<URL>" for test case "<TestName>"
    When I set plan header content type as "<contentType>"
    When I hit the plan API with request body "<RequestBody>" and request method is "<RequestMethod>"
    Then I try to verify the plan status code as "<StatusCode>"
  	Then I try to generate cash flow table as "<ExportCSV>"
    
    Examples: 
      | TestName  		   | URL          | contentType        | RequestBody            | RequestMethod   | StatusCode |  ExportCSV|
      | Plan_Req_001       | /v1/plan     | application/json   | Plan_Request_001.json  | POST            |  200       | real|
        
    @smoke
    Scenario Outline: POST: Running the plan and verifing the status...
    
    Given I want to set plan URL as "<URL>" for test case "<TestName>"
    When I set plan header content type as "<contentType>"
    When I hit the plan API with request body "<RequestBody>" and request method is "<RequestMethod>"
    Then I try to verify the plan status code as "<StatusCode>"
    Then I try to generate cash flow table as "<ExportCSV>"
    0..
    Examples: 
      | TestName           | URL          | contentType        | RequestBody            | RequestMethod   | StatusCode | ExportCSV|
      | Plan_Req_002       | /v1/plan     | application/json   | Plan_Request_002.json  | POST            |  200       | real     |
     
 
 
     