package api;

import io.restassured.response.Response;
import models.User;

import static io.restassured.RestAssured.given;

public class ApiUser {

    private static final String PATH_REGISTER = "/auth/register";
    private static final String PATH_LOGIN = "/auth/login";
    private static final String PATH_DELETE = "/auth/user";

    public static Response createUser(User user) {
        return given()
                .log().all()
                .contentType("application/json")
                .body(user)
                .post(PATH_REGISTER)
                .then()
                .log().all()
                .extract()
                .response();
    }

    public static Response loginUser(User user) {
        return given()
                .log().all()
                .contentType("application/json")
                .body(user)
                .post(PATH_LOGIN)
                .then()
                .log().all()
                .extract()
                .response();
    }

    public static Response deleteUser(String accessToken) {
        return given()
                .log().all()
                .header("Authorization", "Bearer " + accessToken)
                .delete(PATH_DELETE)
                .then()
                .log().all()
                .extract()
                .response();
    }
}
