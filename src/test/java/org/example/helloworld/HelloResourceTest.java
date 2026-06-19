package org.example.helloworld;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class HelloResourceTest {

    @Test
    void rootReturnsHelloWorld() {
        given()
            .when()
            .get("/")
            .then()
            .statusCode(200)
            .body(is("Hello, World!"));
    }

    @Test
    void healthReturnsOk() {
        given()
            .when()
            .get("/health")
            .then()
            .statusCode(200)
            .body("status", is("ok"));
    }

    @Test
    void unknownRouteReturns404() {
        given().when().get("/unknown").then().statusCode(404);
    }
}
