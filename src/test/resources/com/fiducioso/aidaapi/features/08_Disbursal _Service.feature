Feature: Starting: AIDA API Automation Framework(AAAF)...
Description: The purpose of this AAAF is to test different functionality of AIDA API.
  
    
    Scenario Outline: Executing the Current Plan request 001 and comparing the response...
    Given   I want to set disbursal service URL as "<URL>" for test case "<TestName>"
    When    I set disbursal service header content type as "<contentType>"
    When    I hit the disbursal service API with request body "<RequestBody>" and request method is "<RequestMethod>"

     Examples: 
      | TestName        | URL       	   				| contentType        | RequestBody               | RequestMethod| StatusCode |
      | TC_Req_001      | /v1/disbursal/unplanned		| application/json   | Disbursal_Request_006.json| POST         |  200       | 

    
    Scenario Outline: Executing the Current Plan request 002 and comparing the response...
    Given   I want to set disbursal service URL as "<URL>" for test case "<TestName>"
    When    I set disbursal service header content type as "<contentType>"
    When    I hit the disbursal service API with request body "<RequestBody>" and request method is "<RequestMethod>"

     Examples: 
      | TestName        | URL       	   		 | contentType        | RequestBody               | RequestMethod   | StatusCode |
      | TC_Req_002      | /v1/disbursal/annual   | application/json   | Disbursal_Request_001.json| POST            |  200       |
    
   
    
    Scenario Outline: Executing the Current Plan request 004 and comparing the response...
    Given   I want to set disbursal service URL as "<URL>" for test case "<TestName>"
    When    I set disbursal service header content type as "<contentType>"
    When    I hit the disbursal service API with request body "<RequestBody>" and request method is "<RequestMethod>"

     Examples: 
      | TestName        | URL       	   		       | contentType        | RequestBody               | RequestMethod   | StatusCode |
      | TC_Req_004      | /v1/disbursal/roth-conversion| application/json   | Disbursal_Request_003.json| POST            |  200       |
      
      
   