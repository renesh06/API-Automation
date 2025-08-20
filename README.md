# AIDA Api Automation 
This project is a plan project with Cucumber framework to automate Rest API's.
  - Automation of restfull api or webservices projects with Rest Assured
  - This also includes the extent reporting.

# Run
Below command is used for running in Command Line
- mvn test

AIDA API project structured description with new changes. 

As we are using cucumber & rest assured based framework all our flow based on three components:-

1.	Runner Class 		- for running the Test Case
2.	Features file 		- for test cases update.
3.	Step definition Class 	- for method descriptions

This project was properly structured for plan and report separately. So that they can work independently.

> We can run a plan and report request in a separate feature file, it is easy to run and update test cases. Feature files are named as below:-

    	-  01_Plan.feature 
    	-  02_Report.feature. 

> Step definition files are also separated for plan and report. So, that it will be easy to track and update the code in future. Step definition files are named as below:-

   	- Planstepdefinitions.java
   	- Reportstepdefinitions.java

> Created separate folders of request & response for plan. Where you will find all the request and response json files for plan, each response will be captured with time stamp. Folders are named as below:-
    	- dataset_plan_req
    	- dataset_plan_res    

> Created separate folders of request, response & pdf for report. Where you will find all the request & response json and pdf files generated for report. Response json and pdf files will be captured with time stamp. Folders are named as below:-

 	- dataset_report_req 
    	- dataset_report_res 
	- report_pdf 

> To compare the plan json we have a separate folder, where we need to put all the json files to compare. Folders are named as below:-

	- dataset_plan_com

> To compare the report pdf we have a separate folder, where we need to put all the report pdf files to compare. Folders are named as below:-

	-report_pdf_com
  

> At last we have an html report folder, where we will have all the html report generated for the plan & report request. Each html file will be captured with the time stamp. Folders are named as below:-

	-html_reports

