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
					{"id":8477478,"name":"Msgr. Subhashini Panicker","email":"panicker_subhashini_msgr@williamson-hagenes.test","gender":"male","status":"inactive"},
					{"id":8477477,"name":"Amrita Gupta","email":"gupta_amrita@hagenes.test","gender":"male","status":"inactive"},
					{"id":8477475,"name":"Saroja Asan","email":"asan_saroja@quigley-howell.test","gender":"female","status":"active"},
					{"id":8477474,"name":"Vaishno Kaul","email":"kaul_vaishno@mayer.test","gender":"female","status":"inactive"},
					{"id":8477473,"name":"Shrishti Khatri","email":"khatri_shrishti@considine.example","gender":"female","status":"active"},
					{"id":8477471,"name":"Rev. Chandra Talwar","email":"talwar_chandra_rev@rath.example","gender":"female","status":"active"},
					{"id":8477470,"name":"Mrs. Garud Marar","email":"garud_marar_mrs@gerhold-kassulke.example","gender":"male","status":"inactive"},
					{"id":8477469,"name":"Goswamee Agarwal","email":"goswamee_agarwal@lockman.test","gender":"female","status":"inactive"},
					{"id":8477468,"name":"Dwaipayana Embranthiri","email":"embranthiri_dwaipayana@runte.test","gender":"female","status":"inactive"},
					{"id":8477467,"name":"Abhaya Shah","email":"shah_abhaya@powlowski.test","gender":"male","status":"active"}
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
