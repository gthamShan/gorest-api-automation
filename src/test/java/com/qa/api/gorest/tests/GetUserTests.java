package com.qa.api.gorest.tests;

import java.util.HashMap;
import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.qa.api.base.BaseTest;
import com.qa.api.constants.APIConstants;
import com.qa.api.constants.AuthType;
import com.qa.api.utils.ApiAssert;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

public class GetUserTests extends BaseTest {

	@Test
	public void getAllUsersTest() {
		Response response = restClient.get(BASE_URL_GOREST, GOREST_USERS_ENDPOINT, null, null, AuthType.NO_AUTH,
				ContentType.JSON);
		Assert.assertEquals(response.statusCode(), APIConstants.HTTP_OK);
		String expectedJson = """
				[
				    {"id":8475764,"name":"Gobinda Dubashi","email":"gobinda_dubashi@kemmer-anderson.example","gender":"female","status":"active"},
				    {"id":8475763,"name":"Charuvrat Pandey DDS","email":"dds_pandey_charuvrat@braun-fritsch.test","gender":"male","status":"inactive"},
				    {"id":8475762,"name":"Suma Acharya","email":"suma_acharya@abbott-stanton.test","gender":"female","status":"inactive"},
				    {"id":8475761,"name":"Aatreya Kocchar","email":"kocchar_aatreya@oreilly.test","gender":"male","status":"inactive"},
				    {"id":8475760,"name":"Kalinda Abbott","email":"abbott_kalinda@auer.example","gender":"female","status":"inactive"},
				    {"id":8475759,"name":"Gandharva Asan","email":"asan_gandharva@leffler.test","gender":"male","status":"inactive"},
				    {"id":8475758,"name":"Lal Bandopadhyay I","email":"lal_bandopadhyay_i@kirlin.example","gender":"male","status":"inactive"},
				    {"id":8475757,"name":"Bhupati Khan JD","email":"jd_bhupati_khan@hagenes-vandervort.example","gender":"female","status":"active"},
				    {"id":8475756,"name":"Param Ahluwalia","email":"param_ahluwalia@predovic.test","gender":"male","status":"inactive"},
				    {"id":8475755,"name":"Chandramauli Butt","email":"chandramauli_butt@swift.test","gender":"female","status":"inactive"}
				]
				""";
		ApiAssert.assertJsonEquals(response.getBody().asString(), expectedJson);
	}

	@Test
	public void getAllUsersWithQueryParamsTest() {
		Map<String, String> queryMap = new HashMap<String, String>();
		queryMap.put("name", "naveen");
		queryMap.put("status", "active");
		
		String expectedJson = """
				[
					{"id":8332781,"name":"Naveen Desai","email":"desai_naveen@bogisich.test","gender":"male","status":"active"},
					{"id":8331879,"name":"Naveen Menon","email":"naveen_menon@von.test","gender":"female","status":"active"}
				]
				""";
		Response response = restClient.get(BASE_URL_GOREST, GOREST_USERS_ENDPOINT, queryMap, null, AuthType.NO_AUTH,
				ContentType.JSON);
		Assert.assertEquals(response.statusCode(), 200);
		Assert.assertTrue(response.statusLine().contains("OK"));
		ApiAssert.assertJsonEquals(response.getBody().asString(), expectedJson);
	}

}
