package com.fiducioso.aidaapi.stepdefinitions;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
import com.fasterxml.jackson.core.TreeNode;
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

public class PlanStepDefinitions {

	static Logger logger = LoggerFactory.getLogger(PlanStepDefinitions.class);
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
	public static Response response;

	@Given("^I want to set plan URL as \"([^\"]*)\" for test case \"([^\"]*)\"$")
	public void setAPIEndpointURL(String URL, String TestName) throws IOException {
		String classPath = System.getProperty("user.dir");
		String filePath = classPath + "\\Env.properties";
		Properties prob = new Properties();
		FileReader reader = new FileReader(filePath);
		prob.load(reader);
		String env = prob.get("Plan_Env").toString();
		String apiHostName = "https://nmtre-aidaaio-api-" + env + ".apps.test.com";
		// String apiHostName =
		// "https://nm-aida-api-dev.app.incomediscovery.com";
		apiEndPointUri = String.format("%s%s", apiHostName, URL);
		NW_AIDA_Test = TestName;
		Reporter.addStepLog(Status.PASS + " :: Cucumber Hostname URL is :: " + apiEndPointUri);
		logger.info("Cucumber Hostname URL is :: " + "<pre>" + apiEndPointUri + "</pre>");
		logger.info("Cucumber Test case name is :: " + "<pre>" + NW_AIDA_Test + "</pre>");
	}

	@When("^I set plan header content type as \"([^\"]*)\"$")
	public void setHeader(String contentType) {
		if (contentType != null && !contentType.isEmpty()) {
			CONTENT_TYPE = contentType.equalsIgnoreCase("application/json") ? "application/json\r\n" : contentType;

			Reporter.addStepLog(Status.PASS + " :: content type is :: " + CONTENT_TYPE);
			logger.info("Content type is :: :: " + "<pre>" + CONTENT_TYPE + "</pre>");
			// logger.info("Content type is :: " + "<pre>" + CONTENT_TYPE +
			// "</pre>");

		} else {
			Reporter.addStepLog(Status.FAIL + " :: content type cannot be null or empty!");
			logger.info("<pre>" + "Content type cannot be null or empty!" + "</pre>");
		}
	}

	@When("^I hit the plan API with request body \"([^\"]*)\" and request method is \"([^\"]*)\"$")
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
			FILE_PATH = classPath + AidaApiRunner.aida_plan_req_path + requestBodyPath;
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
		logger.info("Response Body is :: " + "<pre>" + ACT_RESPONSEBODY + "</pre>");
		String actual_response = ACT_RESPONSEBODY;
		ObjectMapper mapper = new ObjectMapper();
		// String fileName = new SimpleDateFormat("yyyyMMddHHmm").format(new
		// Date());
		JsonNode actualObj = mapper.readTree(actual_response);
		String classPath = System.getProperty("user.dir");
		mapper.writeValue(
				new File(classPath + AidaApiRunner.aida_plan_res_path + "response_" + Hooks.timeStamp + ".json"),
				actualObj);
		Reporter.addStepLog(Status.PASS + "<pre>" + " :: Request successfully processed" + "</pre>");
		Reporter.addStepLog("Response is :: " + "<pre>" + ACT_RESPONSEBODY + "</pre>");
	}

	@Then("^I try to verify the plan status code as \"([^\"]*)\"$")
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

	@Then("^I try to verify the plan response value \"([^\"]*)\"$")
	public void verifyResponseValue(String EX_RESPONSEBODY) throws Throwable {
		JSONParser parser = new JSONParser();
		String classPath = System.getProperty("user.dir");

		if (EX_RESPONSEBODY != null && !EX_RESPONSEBODY.isEmpty()) {
			FILE_RESPONSE = classPath + AidaApiRunner.aida_plan_comp_path + EX_RESPONSEBODY;
			logger.info("Path of response comparison file is :: " + "<pre>" + FILE_RESPONSE + "</pre>");

			try (FileReader reader = new FileReader(FILE_RESPONSE)) {
				Object obj = parser.parse(reader);
				EX_RESPONSEBODY = obj.toString();
				String expected_response = EX_RESPONSEBODY;
				String actual_response = ACT_RESPONSEBODY;
				ObjectMapper mapper = new ObjectMapper();
				// String fileName = new
				// SimpleDateFormat("yyyyMMddHHmm").format(new Date());
				JsonNode actualObj = mapper.readTree(actual_response);
				JsonNode expectedObj = mapper.readTree(expected_response);
				mapper.writeValue(new File(classPath + AidaApiRunner.aida_plan_res_path + Hooks.timeStamp + ".json"),
						actualObj);
				((ObjectNode) actualObj).remove("requestId");
				JsonNode diff = JsonDiff.asJson(actualObj, expectedObj);
				String jsonobjdiff = diff.toString();
				if (diff.size() == 0) {
					logger.info("\n"
							+ "------------------------------------------------------------------------------------------------------------------------------------------------------------------------------"
							+ "\n"
							+ "			Great! Expected Plan response successfully mathches with Actual response :: "
							+ " " + diff.size() + " " + "objects are missing" + "\n"
							+ "----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------");
					Reporter.addStepLog(Status.PASS + "<pre>" + " "
							+ " : Great! Expected Plan response successfully mathches with Actual response "
							+ "</pre>");
				} else if (diff.size() <= 100) {
					Reporter.addStepLog(Status.FAIL + "<pre>" + " "
							+ " : Expected Plan response does not match with Actual Plan response: " + expectedObj
							+ "</pre>");
					logger.info("\n"
							+ "------------------------------------------------------------------------------------------------------------------------------------------------------------------------------"
							+ "\n" + "			Oops! Expected Plan response does not match with Actual response."
							+ "\n" + "			The following are the " + "'" + diff.size() + "'"
							+ " json objects not matching. Please fix and re-run the plan:" + "\n" + " " + jsonobjdiff
							+ " " + "\n"
							+ "----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------");
				} else {
					logger.info("\n"
							+ "------------------------------------------------------------------------------------------------------------------------------------------------------------------------------"
							+ "\n" + "			Oops! Expected response is not matching at all." + "\n"
							+ "			When json objects mis-match count is less than 100 it will display all mismactching objects, otherwise it will not. It seems around "
							+ "'" + diff.size() + "'" + " objects are missing." + "\n"
							+ "			Please validate your json to compare..." + "\n"
							+ "----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------");
				}
			} catch (UnsupportedEncodingException e) {
				e.printStackTrace();

			} catch (FileNotFoundException e) {
				throw new Exception("Json response file was not present");

			} catch (IOException e) {
				e.printStackTrace();
			}
		}

	}

	@Then("^I try to generate cash flow table as \"([^\"]*)\"$")
	public void JsonToExcelExport(String ExportCSV) throws Throwable {

		String classPath = System.getProperty("user.dir");
		String actual_response = ACT_RESPONSEBODY;
		ObjectMapper mapper = new ObjectMapper();
		JsonNode actualObj = mapper.readTree(actual_response);
		mapper.writeValue(new File(classPath + AidaApiRunner.aida_report_tar_path + "Response.json"), actualObj);
		// String file = AidaApiRunner.class.getClass().getPackage() +
		// "output/com/fiducioso/aidaapi/aida_export_csv/Response.json";
		// String getJsonFile =
		// "D:\\aida_aaf_June1\\output\\com\\fiducioso\\aidaapi\\aida_report_tar\\Response.json";
		String getJsonFile = classPath + AidaApiRunner.aida_report_tar_path + "Response.json";
		// String saveCSVFile =
		// ("D:\\aida_aaf_June1\\output\\com\\fiducioso\\aidaapi\\aida_export_csv");
		String saveCSVFile = classPath + AidaApiRunner.aida_export_csv_path;

		try {
			ObjectMapper objectMapper = new ObjectMapper();
			JsonNode jsonTree = objectMapper.readTree(new File(getJsonFile));
			String jsonString = new ObjectMapper().writerWithDefaultPrettyPrinter()
					.writeValueAsString(jsonTree.get("output").get(ExportCSV));
			HashMap<String, Object> nodeObject = new ObjectMapper().readValue(jsonString, HashMap.class);
			List<String> headers1 = new ArrayList<String>();
			List<String> headers2 = new ArrayList<String>();
			int x = 0;
			int headerCount = 0;
			ArrayList<ArrayList<Integer>> aList1 = new ArrayList<ArrayList<Integer>>();
			for (Map.Entry<String, Object> entry : nodeObject.entrySet()) {
				String key = entry.getKey();
				Object value = entry.getValue();
				if (value instanceof Map) {
					Map<String, Object> subMap = (Map<String, Object>) value;
					for (Map.Entry<String, Object> map : subMap.entrySet()) {
						if (map.getValue() instanceof ArrayList) {
							List<Map<String, Object>> list = (ArrayList<Map<String, Object>>) map.getValue();
							for (Map<String, Object> data : list) {
								Map<String, Object> dataMap = (Map<String, Object>) data;
								int k = 0;
								String headerkey = "";
								for (Map.Entry<String, Object> mp : dataMap.entrySet()) {
									ArrayList<Integer> a2 = new ArrayList<Integer>();
									if (k == 0) {
										headerkey = (String) mp.getValue();

									} else {
										if (mp.getValue() instanceof ArrayList) {
											ArrayList<Integer> a22 = new ArrayList<Integer>();

											String mapKey1 = (mp.getValue() instanceof ArrayList) ? (String) mp.getKey()
													: (String) mp.getValue();
											headers1.add(headerkey);
											headers2.add(mapKey1);
											a22.addAll((Collection<? extends Integer>) mp.getValue());
											aList1.add(a22);
											headerCount++;
										}
									}
									k++;
								}

							}
						}
					}

				} else if (value instanceof ArrayList) {
					List<Map<String, Object>> list = (ArrayList<Map<String, Object>>) value;
					for (Map<String, Object> data : list) {
						Map<String, Object> dataMap = (Map<String, Object>) data;
						int i = 0;
						String headerkey1 = "";
						for (Map.Entry<String, Object> map : dataMap.entrySet()) {

							if (map.getValue() instanceof ArrayList) {
								ArrayList<Integer> a2 = new ArrayList<Integer>();
								String headerkey2 = "";
								if (i == 0) {
									String head = (String) map.getValue();
									headerkey1 = head.startsWith("/") ? head.substring(1) : head;
								} else {
									String mapKey = (map.getValue() instanceof ArrayList) ? (String) map.getKey()
											: (String) map.getValue();
									headers1.add(headerkey1);
									headers2.add(mapKey);
									headerCount++;
									a2.addAll((Collection<? extends Integer>) map.getValue());
									aList1.add(a2);
								}
								i++;

							} else {
								if (i == 0) {
									String head = (String) map.getValue();
									headerkey1 = head.startsWith("/") ? head.substring(1) : head;
								} else if (i == 1) {
									String head = (String) map.getValue();
									headerkey1 = head.startsWith("/") ? head.substring(1) : head;
								} else {
								}
								i++;
							}
						}
					}
				}

			}
			int[][] xyz = new int[aList1.get(0).toArray().length][headerCount];
			matrix(aList1, xyz);

			ArrayList<ArrayList<Integer>> values1 = new ArrayList<ArrayList<Integer>>();

			for (int i = 0; i < xyz.length; i++) {
				ArrayList<Integer> values2 = new ArrayList<Integer>();
				for (int j = 0; j < xyz[i].length; j++) {
					values2.add(xyz[i][j]);
				}
				values1.add(values2);

			}
			// String fileName = new SimpleDateFormat("MMddHHmm").format(new
			// Date());
			FileWriter csvWriter = new FileWriter(saveCSVFile + ExportCSV + "_" + Hooks.timeStamp + ".csv");
			for (int i = 0; i < headers1.size(); i++)
				csvWriter.append(headers1.get(i) + ",");
			csvWriter.append("\n");
			for (int i = 0; i < headers2.size(); i++)
				csvWriter.append(headers2.get(i) + ",");
			csvWriter.append("\n");

			for (int i = 0; i < values1.size(); i++) {
				ArrayList<Integer> temVal = new ArrayList<Integer>();
				temVal = values1.get(i);
				for (int j = 0; j < temVal.size(); j++) {
					csvWriter.append(temVal.get(j) + ",");
				}
				csvWriter.append("\n");
			}

			csvWriter.close();
			System.out.println(ExportCSV + ".csv file is created ...");

		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("Unable to create " + ExportCSV + ".csv file...");
		}

	}

	public static int[][] matrix(ArrayList<ArrayList<Integer>> aList, int[][] xyz) throws ParseException {

		for (int i = 0; i < aList.size(); i++) {
			Object[] a1Object = aList.get(i).toArray();
			for (int j = 0; j < a1Object.length; j++) {
				xyz[j][i] = (int) a1Object[j];
			}
		}
		return xyz;
	}
}
