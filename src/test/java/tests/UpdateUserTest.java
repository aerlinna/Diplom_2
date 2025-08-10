package tests;

import com.github.javafaker.Faker;
import helpers.BaseTest;
import helpers.UserClient;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.User;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.Matchers.*;

public class UpdateUserTest extends BaseTest {

    private final UserClient userClient = new UserClient();
    private final Faker faker = new Faker();

    private String accessToken;
    private User user;

    @Before
    public void setUp() {
        user = generateUser();
        Response reg = createUser(user);
        accessToken = reg.then().extract().path("accessToken");
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            deleteUser(accessToken);
        }
    }

    @Step("Генерируем уникального пользователя")
    private User generateUser() {
        return new User(
                faker.internet().emailAddress(),
                faker.internet().password(6, 10),
                faker.name().firstName()
        );
    }

    @Step("Создаем пользователя")
    private Response createUser(User user) {
        return userClient.createUser(user);
    }

    @Step("Удаляем пользователя")
    private void deleteUser(String token) {
        userClient.deleteUser(token);
    }

    @Step("Обновляем пользователя с токеном")
    private Response updateUser(User user, String token) {
        return userClient.updateUser(user, token);
    }

    @Test
    @Description("Изменение email с авторизацией")
    public void updateEmailWithAuth() {
        String newEmail = faker.internet().emailAddress();
        User updated = new User(newEmail, user.getPassword(), user.getName());

        Response upd = updateUser(updated, accessToken);
        upd.then().statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(newEmail));
    }

    @Test
    @Description("Изменение пароля с авторизацией")
    public void updatePasswordWithAuth() {
        String newPass = faker.internet().password(6, 10);
        User updated = new User(user.getEmail(), newPass, user.getName());

        Response upd = updateUser(updated, accessToken);
        upd.then().statusCode(200)
                .body("success", equalTo(true));
    }

    @Test
    @Description("Изменение имени с авторизацией")
    public void updateNameWithAuth() {
        String newName = faker.name().firstName();
        User updated = new User(user.getEmail(), user.getPassword(), newName);

        Response upd = updateUser(updated, accessToken);
        upd.then().statusCode(200)
                .body("success", equalTo(true))
                .body("user.name", equalTo(newName));
    }

    @Test
    @Description("Попытка изменения данных без авторизации — ошибка")
    public void updateUserWithoutAuth() {
        User updated = new User(
                faker.internet().emailAddress(),
                faker.internet().password(6, 10),
                faker.name().firstName()
        );

        Response upd = updateUser(updated, "");
        upd.then().statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }
}
