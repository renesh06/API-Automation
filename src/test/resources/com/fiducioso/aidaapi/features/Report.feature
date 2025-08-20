Feature: POST: Automated NW AIDA API Testing...
Description: POST: The purpose of this feature is to test some NW AIDA API.

    
    Scenario Outline: POST: Running the plan and generating the report...
    
    Given I want to set report URL as "<URL>" for test case "<TestName>"
    When I set report header content type as "<contentType>"
    When I hit the API with report request body "<RequestBody>" and request method is "<RequestMethod>"
    Then I try to verify the report status code is "<StatusCode>"
    Then Generate report pdf file and save
  
    Examples: 
      | TestName  		   | URL            | contentType        | RequestBody          		| RequestMethod   | StatusCode |
      | Report_Req_001     | /v1/report     | application/json   | Report_Request_1_Single.json | POST            |  200       | 
     
    
    Scenario Outline: POST: Running the plan and generating the report... 
    
    Given I want to set report URL as "<URL>" for test case "<TestName>"
    When I set report header content type as "<contentType>"
    When I hit the API with report request body "<RequestBody>" and request method is "<RequestMethod>"
    Then I try to verify the report status code is "<StatusCode>"
    Then Generate report pdf file and save
  
    Examples: 
      | TestName           | URL            | contentType        | RequestBody                 | RequestMethod   | StatusCode |
      | Report_Req_002     | /v1/report     | application/json   | Report_Request_2_Couple.json| POST  			 |  200       | 
     
     
    Scenario Outline: POST: Running the plan and generating the report... 
    
    Given I want to set report URL as "<URL>" for test case "<TestName>"
    When I set report header content type as "<contentType>"
    When I hit the API with report request body "<RequestBody>" and request method is "<RequestMethod>"
    Then I try to verify the report status code is "<StatusCode>"
    Then Generate report HTML tar file and save
 
  
    Examples: 
      | TestName           | URL            | contentType        | RequestBody              | RequestMethod   | StatusCode |
      | Report_Req_003     | /v1/report     | application/json   | Report_Request_Custom.json  | POST            |  200       |
   
     