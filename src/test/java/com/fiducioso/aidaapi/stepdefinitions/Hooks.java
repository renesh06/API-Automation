package com.fiducioso.aidaapi.stepdefinitions;

import java.text.SimpleDateFormat;
import java.util.Date;

import cucumber.api.java.Before;

public class Hooks {
	public static String timeStamp = "";

	@Before
	public void beforeScenario() {
		timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
	}

}
