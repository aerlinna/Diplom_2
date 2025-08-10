package api;

import io.restassured.response.Response;
import models.Order;

import static io.restassured.RestAssured.given;

public class ApiOrder {

    private static final String PATH_ORDER_CREATE = "/orders";
    private static final String PATH_INGREDIENTS = "/ingredients";

    public static Response createOrder(Order order, String accessToken) {
        return given()
                .log().all()
                .contentType("application/json")
                .header("Authorization", "Bearer " + accessToken) // добавили Bearer
                .body(order)
                .post(PATH_ORDER_CREATE)
                .then()
                .log().all()
                .extract()
                .response();
    }

    public static Response createOrderWithoutAuth(Order order) {
        return given()
                .log().all()
                .contentType("application/json")
                .body(order)
                .post(PATH_ORDER_CREATE)
                .then()
                .log().all()
                .extract()
                .response();
    }

    public static Response getIngredients() {
        return given()
                .log().all()
                .get(PATH_INGREDIENTS)
                .then()
                .log().all()
                .extract()
                .response();
    }
}
