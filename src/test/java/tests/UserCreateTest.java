package tests;

import com.github.javafaker.Faker;
import helpers.BaseTest;
import helpers.UserClient;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.User;
import org.junit.After;
import org.junit.Test;

import static org.hamcrest.Matchers.*;

public class UserCreateTest extends BaseTest {

    private final UserClient userClient = new UserClient();
    private final Faker faker = new Faker();
    private String token;

    @After
    public void cleanup() {
        if (token != null) {
            deleteUser(token);
        }
    }

    @Step("Удаление пользователя по токену")
    private void deleteUser(String token) {
        userClient.deleteUser(token);
        token = null;
    }

    private User generateUser() {
        String email = faker.internet().emailAddress();
        String password = faker.internet().password(6, 10);
        String name = faker.name().firstName();
        return new User(email, password, name);
    }

    @Test
    @Description("Создание уникального пользователя")
    public void createUniqueUser() {
        User user = generateUser();

        Response response = userClient.createUser(user);
        token = response.then().extract().path("accessToken");

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(user.getEmail()));
    }

    @Test
    @Description("Создание пользователя с уже зарегистрированным email")
    public void createDuplicateUser() {
        User user = generateUser();

        Response reg1 = userClient.createUser(user);
        token = reg1.then().extract().path("accessToken");

        Response reg2 = userClient.createUser(user);
        reg2.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));
    }

    @Test
    @Description("Создание пользователя с пустым email")
    public void createUserEmptyEmail() {
        User user = new User("", faker.internet().password(6,10), faker.name().firstName());

        Response response = userClient.createUser(user);
        response.then()
                .statusCode(403)
                .body("success", equalTo(false));
    }

    @Test
    @Description("Создание пользователя с пустым паролем")
    public void createUserEmptyPassword() {
        User user = new User(faker.internet().emailAddress(), "", faker.name().firstName());

        Response response = userClient.createUser(user);
        response.then()
                .statusCode(403)
                .body("success", equalTo(false));
    }

    @Test
    @Description("Создание пользователя с пустым именем")
    public void createUserEmptyName() {
        User user = new User(faker.internet().emailAddress(), faker.internet().password(6,10), "");

        Response response = userClient.createUser(user);
        response.then()
                .statusCode(403)
                .body("success", equalTo(false));
    }
}
