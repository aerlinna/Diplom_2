package tests;

import com.github.javafaker.Faker;
import helpers.BaseTest;
import helpers.IngredientClient;
import helpers.OrderClient;
import helpers.UserClient;
import io.qameta.allure.Description;
import io.restassured.response.Response;
import models.User;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;

public class CreateOrderTest extends BaseTest {

    private final UserClient userClient = new UserClient();
    private final IngredientClient ingredientClient = new IngredientClient();
    private final OrderClient orderClient = new OrderClient();
    private final Faker faker = new Faker();

    private static final String INVALID_ID = "wrong_hash";

    private String token;
    private List<String> ingredients;

    @Before
    public void before() {
        ingredients = ingredientClient.getIngredients()
                .then().statusCode(200)
                .extract().path("data._id");
    }

    @After
    public void after() {
        if (token != null) {
            userClient.deleteUser(token);
            token = null;
        }
    }

    private User genUser() {
        return new User(
                faker.internet().emailAddress(),
                faker.internet().password(6, 10),
                faker.name().firstName()
        );
    }

    @Test
    @Description("Create order with auth and ingredients")
    public void withAuth() {
        User user = genUser();
        Response reg = userClient.createUser(user);
        token = reg.then().extract().path("accessToken");

        Response order = orderClient.createOrder(Collections.singletonList(ingredients.get(0)), token);
        order.then().statusCode(200)
                .body("success", equalTo(true))
                .body("order.number", notNullValue());
    }

    @Test
    @Description("Create order without auth")
    public void noAuth() {
        Response order = orderClient.createOrder(Collections.singletonList(ingredients.get(0)), "");
        order.then().statusCode(200)
                .body("success", equalTo(true))
                .body("order.number", notNullValue());
    }

    @Test
    @Description("Create order with auth but no ingredients")
    public void noIngredients() {
        User user = genUser();
        Response reg = userClient.createUser(user);
        token = reg.then().extract().path("accessToken");

        Response order = orderClient.createOrder(Collections.emptyList(), token);
        order.then().statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @Description("Create order with invalid ingredient id")
    public void invalidIngredient() {
        User user = genUser();
        Response reg = userClient.createUser(user);
        token = reg.then().extract().path("accessToken");

        Response order = orderClient.createOrder(Collections.singletonList(INVALID_ID), token);
        order.then()
                .statusCode(500);
    }

}
