package com.fiducioso.aidaapi.stepdefinitions;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.Properties;

import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.junit.Assert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aventstack.extentreports.Status;
import com.cucumber.listener.Reporter;
import com.flipkart.zjsonpatch.*;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.canvas.parser.PdfTextExtractor;
import com.sun.org.apache.xerces.internal.util.SynchronizedSymbolTable;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fiducioso.aidaapi.runner.AidaApiRunner;

import cucumber.api.java.en.And;
import cucumber.api.java.en.Given;
import cucumber.api.java.en.Then;
import cucumber.api.java.en.When;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import junit.framework.AssertionFailedError;

public class ReportStepDefinitions {

	static Logger logger = LoggerFactory.getLogger(ReportStepDefinitions.class);
	public static String apiEndPointUri;
	public static String NW_AIDA_Test;
	public static String CONTENT_TYPE;
	public static String STATUS_CODE;
	public static String FILE_PATH;
	public static String REQUESTBODY;
	public static String ACT_RESPONSEBODY;
	public static String FILE_RESPONSE;
	public static String EX_RESPONSEBODY;
	public static String PDF_PATH;
	public static String TAR_PATH;
	public static String EX_PDFPATH;
	public static Response response;

	@Given("^I want to set report URL as \"([^\"]*)\" for test case \"([^\"]*)\"$")
	public void setAPIEndpointURL(String URL, String TestName) throws IOException {

		String classPath = System.getProperty("user.dir");
		String filePath = classPath + "\\Env.properties";
		Properties prob = new Properties();
		FileReader reader = new FileReader(filePath);
		prob.load(reader);
		String env = prob.get("Report_Env").toString();
		String apiHostName = "https://nm-aida-api-" + env + ".app.incomediscovery.com";
		apiEndPointUri = String.format("%s%s", apiHostName, URL);
		NW_AIDA_Test = TestName;
		Reporter.addStepLog(Status.PASS + " :: Cucumber Hostname URL is :: " + apiEndPointUri);
		logger.info("Cucumber Hostname URL is :: " + "<pre>" + apiEndPointUri + "</pre>");
		logger.info("Cucumber Test case name is :: " + "<pre>" + NW_AIDA_Test + "</pre>");
	}

	@When("^I set report header content type as \"([^\"]*)\"$")
	public void setHeader(String contentType) {
		if (contentType != null && !contentType.isEmpty()) {
			CONTENT_TYPE = contentType.equalsIgnoreCase("application/json") ? "application/json\r\n" : contentType;

			Reporter.addStepLog(Status.PASS + " :: content type is :: " + CONTENT_TYPE);
			logger.info("Content type is :: " + "<pre>" + CONTENT_TYPE + "</pre>");

		} else {
			Reporter.addStepLog(Status.FAIL + " :: content type cannot be null or empty!");
			logger.info("<pre>" + "Content type cannot be null or empty!" + "</pre>");
		}
	}

	@When("^I hit the API with report request body \"([^\"]*)\" and request method is \"([^\"]*)\"$")
	public void submitRequest(String requestBodyPath, String requestType) throws Throwable {
		RestAssured.baseURI = apiEndPointUri;
		RestAssured.urlEncodingEnabled = true;
		RestAssured.config = RestAssured.config.encoderConfig(
				RestAssured.config.getEncoderConfig().appendDefaultContentCharsetToContentTypeIfUndefined(false));
		RequestSpecification request = RestAssured.given();
		request.header("Content-Type", CONTENT_TYPE);

		if (requestBodyPath != null && !requestBodyPath.isEmpty() && requestType.equalsIgnoreCase("POST")
				|| requestType.equalsIgnoreCase("PUT")) {
			JSONParser jsonParser = new JSONParser();
			String classPath = System.getProperty("user.dir");
			FILE_PATH = classPath + AidaApiRunner.aida_report_req_path + requestBodyPath;

			logger.info("Path of requestbody file is :: " + "<pre>" + FILE_PATH + "</pre>");
			try (FileReader reader = new FileReader(FILE_PATH)) {
				Object obj = jsonParser.parse(reader);
				REQUESTBODY = obj.toString();
				logger.info("Request Body is :: " + "<pre>" + REQUESTBODY + "</pre>");
				if (REQUESTBODY.length() > 0) {
					request.body(REQUESTBODY);
					response = request.post();
				} else {
					Reporter.addStepLog(Status.FAIL + "<pre>" + " :: Request Body cannot be null or empty!" + "</pre>");
					logger.info("</pre>" + " Request Body cannot be null or empty!" + "</pre>");
				}
			} catch (UnsupportedEncodingException e) {
				e.printStackTrace();

			} catch (FileNotFoundException e) {
				throw new Exception("Json request file was not present");

			} catch (IOException e) {

				e.printStackTrace();
			}
		} else if (requestType.equalsIgnoreCase("GET")) {
			response = request.get();
		}

		STATUS_CODE = String.valueOf(response.getStatusCode());
		ACT_RESPONSEBODY = response.getBody().asString();
		System.out.println(ACT_RESPONSEBODY);
		String actual_response = ACT_RESPONSEBODY;
		ObjectMapper mapper = new ObjectMapper();
		// String fileName = new SimpleDateFormat("yyyyMMddHHmm").format(new
		// Date());
		JsonNode actualObj = mapper.readTree(actual_response);
		String classPath = System.getProperty("user.dir");
		mapper.writeValue(
				new File(classPath + AidaApiRunner.aida_report_res_path + "response_" + Hooks.timeStamp + ".json"),
				actualObj);
		Reporter.addStepLog(Status.PASS + "<pre>" + " :: Request successfully processed" + "</pre>");
		Reporter.addStepLog("Response is :: " + "<pre>" + ACT_RESPONSEBODY + "</pre>");
	}

	@Then("^I try to verify the report status code is \"([^\"]*)\"$")
	public void verifyStatusCode(String statusCode) {
		if (statusCode.equals(String.valueOf(STATUS_CODE))) {
			System.out.println(statusCode);
			Assert.assertEquals(STATUS_CODE, statusCode);
			Reporter.addStepLog(Status.PASS + " :: Status Code is :: " + STATUS_CODE);
			logger.info("Status Code is :: " + STATUS_CODE);
		} else {
			Assert.assertEquals(STATUS_CODE, statusCode);
			Reporter.addStepLog(Status.FAIL + " :: Status Code is :: " + STATUS_CODE);
			logger.info("Status Code is not as expected :: " + STATUS_CODE);
		}
	}

	@Then("Generate report HTML tar file and save")
	public void generateHTMLtarFilefromBase64encodedData() throws IOException {
		boolean success = false;
		String actual_response = ACT_RESPONSEBODY;

		// Extracting Base64 Encoded Data from JSON file inside the node
		// "report->content"
		ObjectMapper mapper = new ObjectMapper();
		JsonNode actualObj = mapper.readTree(actual_response);
		String encoded64pdf = ((ObjectNode) actualObj).get("report").get("content").asText().toString();

		// File path to save the HTML tar file with date and time
		// String fileName = new SimpleDateFormat("yyyyMMddHHmm").format(new
		// Date());
		String classPath = System.getProperty("user.dir");
		TAR_PATH = classPath + AidaApiRunner.aida_pdf_path + "Aida_" + Hooks.timeStamp + ".pdf";
		File file = new File(TAR_PATH);

		// converting Base64 encoded data into HTML TAR file
		try (FileOutputStream fos = new FileOutputStream(file);) {
			String encodedvalue = encoded64pdf;
			byte[] decoder = Base64.getDecoder().decode(encodedvalue);
			fos.write(decoder);
			Reporter.addStepLog(Status.PASS + ":: HTML TAR File generated and saved here ==>" + "<pre>" + "<a href='"
					+ TAR_PATH + "'>HTML TAR File</a>" + "</pre>");
			logger.info(Status.PASS + "<pre>" + ":: HTML TAR File Saved here ==>" + TAR_PATH + "</pre>");
			System.out.println("HTML TAR File Saved");

		} catch (Exception e) {
			Reporter.addStepLog(Status.FAIL + "HTML TAR File not genarated ");
			logger.info("HTML TAR File not generated");
			e.printStackTrace();

		}
	}

	@Then("Generate report pdf file and save")
	public void generatePDFFilefromBase64encodedData() throws IOException {
		String actual_response = ACT_RESPONSEBODY;

		// Extracting Base64 Encoded Data from JSON file inside the node
		// report->content
		ObjectMapper mapper = new ObjectMapper();
		JsonNode actualObj = mapper.readTree(actual_response);
		String encoded64pdf = ((ObjectNode) actualObj).get("report").get("content").asText().toString();

		// File path to save the PDF file with date and time
		// String fileName = new SimpleDateFormat("yyyyMMddHHmm").format(new
		// Date());
		String classPath = System.getProperty("user.dir");
		PDF_PATH = classPath + AidaApiRunner.aida_pdf_path + Hooks.timeStamp + ".pdf";
		File file = new File(PDF_PATH);

		// converting Base64 encoded data into PDF
		try (FileOutputStream fos = new FileOutputStream(file);) {
			String encodedvalue = encoded64pdf;
			byte[] decoder = Base64.getDecoder().decode(encodedvalue);
			fos.write(decoder);
			Reporter.addStepLog(Status.PASS + ":: PDF File generated and saved here ==>" + "<pre>" + "<a href='"
					+ PDF_PATH + "'>PDF Document</a>" + "</pre>");
			logger.info(Status.PASS + "<pre>" + ":: PDF File Saved here ==>" + PDF_PATH + "</pre>");
			System.out.println("PDF File Saved");

		} catch (Exception e) {
			Reporter.addStepLog(Status.FAIL + "PDF not genarated ");
			logger.info("PDF not generated");
			e.printStackTrace();

		}
	}

	@Then("^I try to verify report actual pdf and \"([^\"]*)\"$")
	public static void validateValueonPDF(String ExpectedPDF) throws Throwable {
		try {
			// File path to get the expected PDF document.
			String pdfFile = PDF_PATH;
			String textfrompdf = "";
			String pdfFileactual = EX_PDFPATH;
			String textfrompdfactual = "";

			// Converting actual PDF file into text data.
			PdfReader reader = new PdfReader(pdfFile);
			PdfDocument pdfDoc = new PdfDocument(reader);
			int nofpages = pdfDoc.getNumberOfPages();
			for (int i = 1; i <= nofpages; i++) {
				String contentOfPage = PdfTextExtractor.getTextFromPage(pdfDoc.getPage(i));
				textfrompdf = textfrompdf + contentOfPage;
			}
			System.out.println("Actual PDF File in text format================>" + textfrompdf);
			pdfDoc.close();

			// Converting expected PDF file into text data.
			String classPath = System.getProperty("user.dir");
			EX_PDFPATH = classPath + AidaApiRunner.aida_pdf_com_path + ExpectedPDF;

			PdfReader readeractual = new PdfReader(pdfFileactual);
			PdfDocument pdfDocactual = new PdfDocument(readeractual);
			for (int i = 1; i <= pdfDocactual.getNumberOfPages(); i++) {
				String contentOfPageactual = PdfTextExtractor.getTextFromPage(pdfDocactual.getPage(i));
				textfrompdfactual = textfrompdfactual + contentOfPageactual;
			}
			System.out.println("Expected PDF File in text format================>" + textfrompdfactual);
			pdfDocactual.close();

			if (textfrompdf.equals(textfrompdfactual)) {
				System.out.println("Excepted pdf same as same actual pdf");
			} else {
				System.out.println("expected pdf not matching with actual pdf ");
			}

		} catch (FileNotFoundException e) {

			throw new Exception

			("PDF file not found");

		} catch (IOException e) {

			e.printStackTrace();
		}
	}

}