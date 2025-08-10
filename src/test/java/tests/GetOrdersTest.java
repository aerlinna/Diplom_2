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

public class GetOrdersTest extends BaseTest {

    private final UserClient userClient = new UserClient();
    private final IngredientClient ingredientClient = new IngredientClient();
    private final OrderClient orderClient = new OrderClient();
    private final Faker faker = new Faker();

    private String token;
    private List<String> ingredients;

    @Before
    public void init() {
        ingredients = ingredientClient.getIngredients()
                .then().statusCode(200)
                .extract().path("data._id");
    }

    @After
    public void cleanup() {
        if (token != null) {
            userClient.deleteUser(token);
        }
    }

    private User generateUser() {
        String email = faker.internet().emailAddress();
        String password = faker.internet().password(6, 12);
        String name = faker.name().firstName();
        return new User(email, password, name);
    }

    @Test
    @Description("Get orders with auth")
    public void withAuth() {
        User user = generateUser();
        Response reg = userClient.createUser(user);
        token = reg.then().extract().path("accessToken");

        orderClient.createOrder(Collections.singletonList(ingredients.get(0)), token);

        Response orders = orderClient.getUserOrders(token);
        orders.then().statusCode(200)
                .body("success", equalTo(true))
                .body("orders", not(empty()));
    }

    @Test
    @Description("Get orders without auth")
    public void withoutAuth() {
        Response orders = orderClient.getUserOrders("");
        orders.then().statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }
}
