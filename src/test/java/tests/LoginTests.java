package tests;

import auth.LoginBody;
import core.BaseTests;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utils.Utils;
import java.io.FileWriter;
import java.io.IOException;
import static io.restassured.RestAssured.given;

public class LoginTests extends BaseTests {
    private static final Logger logger = LogManager.getLogger(LoginTests.class);

    @DataProvider(name = "loginData")
    public Object[][] loginData() {
        return Utils.getTestData("src/test/resources/data/login-data-test.xlsx", "test-data");
    }
    @Test(dataProvider = "loginData")
    public void loginDataDriven(String usernameOrEmail, String password, String expected) {
        JSONObject body = new JSONObject();
        body.put("usernameOrEmail", usernameOrEmail);
        body.put("password", password);

        Response response = given()
                .header("Content-Type", "application/json")
                .body(body.toString())
                .when()
                .post("/api/rest/login")
                .then()
                .extract().response();

        int statusCode = response.getStatusCode();
        logger.info("=== Login Data Driven Test ===");
        logger.info("User: {}", usernameOrEmail);
        logger.info("Expected: {} | Status Code: {}", expected, statusCode);
        logger.info("Response: {}", response.asString());

        if ("success".equalsIgnoreCase(expected)) {
            Assert.assertEquals(statusCode, 200);
            String token = response.jsonPath().getString("token");
            Assert.assertNotNull(token, "Token should not be null");
            Assert.assertFalse(token.isEmpty(), "Token should not be empty");
            logger.info("✅ TEST PASSED - Login SUCCESS for user: {}", usernameOrEmail);
        } else {
            Assert.assertNotEquals(statusCode, 200);
            logger.info("✅ TEST PASSED - Login FAILED as expected for user: {} (Status: {} )", usernameOrEmail, statusCode);
        }
        logger.info("==============================");
    }

    @Test
    public void login() throws IOException {
        LoginBody loginBody = new LoginBody();

        Response response = given()
                .header("Content-Type", "application/json")
                .body(loginBody.loginValidData().toString())
                .when()
                .post("/api/rest/login")
                .then()
                .extract().response();

        logger.info("=== Login Test ===");
        logger.info("Response: {}", response.asString());

        Assert.assertEquals(response.getStatusCode(), 200);

        String token = response.jsonPath().getString("token");
        Assert.assertNotNull(token, "Token should not be null");
        Assert.assertFalse(token.isEmpty(), "Token should not be empty");
        logger.info("✅ TEST PASSED - Login SUCCESS");
        logger.info("Token: {}", token);

        JSONObject tokenJson = new JSONObject();
        tokenJson.put("token", token);

        try (FileWriter file = new FileWriter("src/test/resources/json/token.json")) {
            file.write(tokenJson.toString(4));
            file.flush();
        }

        logger.info("Token berhasil disimpan di src/test/resources/json/token.json");
        logger.info("==================");
    }
}
