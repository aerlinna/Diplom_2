package api;

import io.restassured.RestAssured;
import io.restassured.response.Response;

public class ApiConfig {

    private static final String BASE_URL = "https://stellarburgers.nomoreparties.site/api";

    public static void init() {
        RestAssured.baseURI = BASE_URL;
    }

    public static boolean checkApiAvailable() {
        Response response = RestAssured
                .given()
                .log().all()
                .get("/ingredients")
                .then()
                .log().all()
                .extract()
                .response();

        return response.statusCode() == 200;
    }
}
