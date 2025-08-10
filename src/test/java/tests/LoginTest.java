package tests;

import helpers.BaseTest;
import helpers.UserClient;
import io.qameta.allure.Description;
import io.restassured.response.Response;
import models.User;
import org.junit.After;
import org.junit.Test;
import com.github.javafaker.Faker;

import static org.hamcrest.Matchers.*;

public class LoginTest extends BaseTest {

    private final UserClient userClient = new UserClient();
    private String token;
    private final Faker faker = new Faker();

    @After
    public void cleanup() {
        if (token != null) {
            userClient.deleteUser(token);
        }
    }

    @Test
    @Description("Login with existing user")
    public void loginValidUser() {
        String email = faker.internet().emailAddress();
        String password = faker.internet().password(6, 10);
        String name = faker.name().firstName();

        User user = new User(email, password, name);
        Response reg = userClient.createUser(user);
        token = reg.then().extract().path("accessToken");

        Response login = userClient.loginUser(user);
        login.then().statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(email));
    }

    @Test
    @Description("Login with wrong credentials")
    public void loginInvalidUser() {
        User user = new User(faker.internet().emailAddress(), faker.internet().password(), faker.name().firstName());
        Response login = userClient.loginUser(user);
        login.then().statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }
}
