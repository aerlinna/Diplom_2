package helpers;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.User;


import static io.restassured.RestAssured.given;

public class UserClient {

    @Step("Создание пользователя")
    public Response createUser(User user) {
        return given()
                .header("Content-type", "application/json")
                .body(user)
                .when()
                .post("/auth/register");
    }

    @Step("Авторизация пользователя")
    public Response loginUser(User user) {
        return given()
                .header("Content-type", "application/json")
                .body(user)
                .when()
                .post("/auth/login");
    }

    @Step("Изменение данных пользователя")
    public Response updateUser(User user, String token) {
        return given()
                .header("Content-type", "application/json")
                .headers(prepareAuthHeader(token))
                .body(user)
                .when()
                .patch("/auth/user");
    }

    @Step("Удаление пользователя")
    public Response deleteUser(String token) {
        return given()
                .headers(prepareAuthHeader(token))
                .when()
                .delete("/auth/user");
    }

    // если токен есть — возвращает хедер с авторизацией, нет - пустую карту
    private static java.util.Map<String, String> prepareAuthHeader(String token) {
        if (token == null || token.isEmpty()) {
            return java.util.Collections.emptyMap();
        }
        return java.util.Collections.singletonMap("Authorization", token);
    }
}
