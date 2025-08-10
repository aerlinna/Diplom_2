package helpers;

import com.google.gson.Gson;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class OrderClient {

    private static final Gson gson = new Gson();

    @Step("Создание заказа")
    public Response createOrder(List<String> ingredients, String token) {
        Map<String, List<String>> bodyMap = Collections.singletonMap("ingredients", ingredients);
        String jsonBody = gson.toJson(bodyMap);

        return given()
                .header("Content-type", "application/json")
                .headers(prepareAuthHeader(token))
                .body(jsonBody)
                .when()
                .post("/orders");
    }

    @Step("Получение заказов пользователя")
    public Response getUserOrders(String token) {
        return given()
                .headers(prepareAuthHeader(token))
                .when()
                .get("/orders");
    }

    private static Map<String, String> prepareAuthHeader(String token) {
        if (token == null || token.isEmpty()) {
            return Collections.emptyMap();
        }
        return Collections.singletonMap("Authorization", token);
    }
}
