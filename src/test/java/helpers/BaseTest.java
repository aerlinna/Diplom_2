package helpers;

import io.restassured.RestAssured;
import org.junit.BeforeClass;

public class BaseTest {

    @BeforeClass
    public static void setUpClass() {
        RestAssured.baseURI = "https://stellarburgers.nomoreparties.site/api";
    }
}
