package com.fiducioso.aidaapi.runner;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyStore;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.net.ssl.KeyManager;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.X509KeyManager;

import org.apache.http.conn.ssl.SSLSocketFactory;
import org.junit.BeforeClass;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;

import com.cucumber.listener.ExtentProperties;
import com.fiducioso.aidaapi.stepdefinitions.Hooks;

import cucumber.api.CucumberOptions;
import cucumber.api.java.Before;
import cucumber.api.junit.Cucumber;
import io.restassured.RestAssured;

@SuppressWarnings("deprecation")
@RunWith(Cucumber.class)

@CucumberOptions(features = { "classpath:com/fiducioso/aidaapi/features" },
		glue = {
		"com.fiducioso.aidaapi.stepdefinitions" },
		plugin = { "pretty",
				"com.cucumber.listener.ExtentCucumberFormatter:",
				"html:output/html-report" },
		monochrome = true,
		dryRun = false,
		strict = false,
		// tags = {"@post_Plan_Request_01"}
		// tags = {"@post_Report_Request_02"}
		tags = { "@smoke" }
// tags = {"@unplanned"}
// tags = {"@roth_conversion"}
// tags={"@Regression"}
)

@SpringBootTest
public class AidaApiRunner {
	static Logger AIDALOG = LoggerFactory.getLogger(AidaApiRunner.class);
	public static final String aida_plan_req_path = "/src/test/resources/com/fiducioso/aidaapi/dataset_plan_req/";
	public static final String aida_report_req_path = "/src/test/resources/com/fiducioso/aidaapi/dataset_report_req/";
	public static final String aida_plan_comp_path = "/src/test/resources/com/fiducioso/aidaapi/dataset_plan_com/";
	public static final String aida_plan_res_path = "/output/com/fiducioso/aidaapi/dataset_plan_res/";

	public static final String aida_report_res_path = "/output/com/fiducioso/aidaapi/dataset_report_res/";
	public static final String aida_pdf_path = "/output/com/fiducioso/aidaapi/aida_report_pdf/";
	public static final String aida_pdf_com_path = "/output/src/test/resources/com/fiducioso/aidaapi/report_pdf_com/";
	// public static final String aida_html_report_path1 =
	// "/output/com/fiducioso/aidaapi/Extent_html_reports/report_";
	public static final String aida_html_report_path = "/output/com/fiducioso/aidaapi/html_report/";
	public static final String aida_report_tar_path = "/output/com/fiducioso/aidaapi/aida_report_tar/";
	public static final String aida_export_csv_path = "/output/com/fiducioso/aidaapi/aida_export_csv/";
	public static final String output_path = "/output/com/fiducioso/aidaapi";
	public static String timeStamp = "";

	@BeforeClass+++++
	public static void configureSSLCerificate() throws Exception {
		String file = AidaApiRunner.class.getClass().getResource("/").getPath() + "/cert/aida-api-dev.p12";
		try (InputStream keyStoreIs = new FileInputStream(file)) {
			char[] keyStorePass = {};
			KeyStore keyStore = KeyStore.getInstance("PKCS12");
			keyStore.load(keyStoreIs, keyStorePass);

			KeyManagerFactory keyManagerFactory = KeyManagerFactory.getInstance("SunX509", "SunJSSE");
			keyManagerFactory.init(keyStore, keyStorePass);

			X509KeyManager x509KeyManager = null;
			for (KeyManager keyManager : keyManagerFactory.getKeyManagers()) {
				if (keyManager instanceof X509KeyManager) {
					x509KeyManager = (X509KeyManager) keyManager;
					break;
				}
			}
			if (x509KeyManager == null) {
				throw new NullPointerException();
			}

			SSLSocketFactory lSchemeSocketFactory = new SSLSocketFactory(keyStore, null);
			RestAssured.config = RestAssured.config().sslConfig(RestAssured.config().getSSLConfig().with()
					.sslSocketFactory(lSchemeSocketFactory).and().allowAllHostnames());

		} catch (Exception ex) {
			throw new RuntimeException("Failed to initialize http client ", ex);
		}
	}

	@BeforeClass
	public static void createFolders() throws IOException {
		// Create Out put folder
		boolean successOutPut = false;

		String userDirForOut = System.getProperty("user.dir") + output_path;
		Path path = Paths.get(userDirForOut);
		Files.createDirectories(path);

		File userDirForOutput = new File(userDirForOut + output_path);
		if (userDirForOutput.exists()) {
			System.out.println("Out put folder already exists ...");
		} else {
			System.out.println("Out put folder not exists, creating now");
			Files.createDirectories(path);
			if (successOutPut) {
				System.out.printf("Successfully created Out put folder : " + output_path);
			} else {
				System.out.printf("Failed to create Out put folder : " + output_path);
			}
		}

		// Html report
		boolean success = false;
		String userDir = System.getProperty("user.dir");
		File htmlReportPath = new File(userDir + aida_html_report_path);
		if (htmlReportPath.exists()) {
			System.out.println("Html report folder already exists ...");
		} else {
			System.out.println("Html report folder not exists, creating now");
			success = htmlReportPath.mkdir();
			if (success) {
				System.out.printf("Successfully created Html report folder : " + aida_html_report_path);
			} else {
				System.out.printf("Failed to create Html report folder : " + aida_html_report_path);
			}
		}

		// Pdf path
		String pdfPath = userDir + AidaApiRunner.aida_pdf_path;

		File fpdf = new File(pdfPath);
		if (fpdf.exists()) {
			System.out.println("aida_report_pdf folder already exists ...");
		} else {
			System.out.println("aida_report_pdf folder not exists, creating now");
			success = fpdf.mkdir();
			if (success) {
				System.out.printf("Successfully created aida_report_pdf folder : " + pdfPath);
			} else {
				System.out.printf("Failed to create aida_report_pdf : " + pdfPath);
			}
		}

		// Plan Res
		String planRes = userDir + AidaApiRunner.aida_plan_res_path;
		File plnres = new File(planRes);
		if (plnres.exists()) {
			System.out.println("aida_plan_res_path folder already exists ...");
		} else {
			System.out.println("aida_plan_res_path folder not exists, creating now");
			success = plnres.mkdir();
			if (success) {
				System.out.printf("Successfully created aida_plan_res_path folder : " + plnres);
			} else {
				System.out.printf("Failed to create aida_plan_res_path : " + plnres);
			}
		}

		// report Res
		String reportRes = userDir + AidaApiRunner.aida_report_res_path;
		File reportres = new File(reportRes);
		if (reportres.exists()) {
			System.out.println("aida_report_res_path folder already exists ...");
		} else {
			System.out.println("aida_report_res_path folder not exists, creating now");
			success = reportres.mkdir();
			if (success) {
				System.out.printf("Successfully created aida_report_res_path folder : " + reportres);
			} else {
				System.out.printf("Failed to create aida_report_res_path : " + reportres);
			}
		}

		// tar report
		String tarreport = userDir + AidaApiRunner.aida_report_tar_path;
		File tarrep = new File(tarreport);
		if (tarrep.exists()) {
			System.out.println("aida_report_tar_path folder already exists ...");
		} else {
			System.out.println("aida_report_tar_path folder not exists, creating now");
			success = tarrep.mkdir();
			if (success) {
				System.out.printf("Successfully created aida_report_tar_path folder : " + tarrep);
			} else {
				System.out.printf("Failed to create aida_report_tar_path : " + tarrep);
			}
		}
		// Csv

		String csvFile = userDir + AidaApiRunner.aida_export_csv_path;
		File csvfl = new File(csvFile);
		if (csvfl.exists()) {
			System.out.println("aida_export_csv_path folder already exists ...");
		} else {
			System.out.println("aida_export_csv_path folder not exists, creating now");
			success = csvfl.mkdir();
			if (success) {
				System.out.printf("Successfully created aida_export_csv_path folder : " + csvfl);
			} else {
				System.out.printf("Failed to create aida_export_csv_path : " + csvfl);
			}
		}

	}

	@BeforeClass
	public static void writeExtentReport() {
		ExtentProperties extentProperties = ExtentProperties.INSTANCE;
		timeStamp = new SimpleDateFormat("yyyyMMddHHmm").format(new Date());
		String userDir = System.getProperty("user.dir");
		extentProperties.setReportPath(userDir + aida_html_report_path + "/Aida_" + timeStamp + ".html");

	}

}