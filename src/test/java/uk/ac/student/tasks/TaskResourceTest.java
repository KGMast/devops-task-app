package uk.ac.student.tasks;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;

import java.util.Map;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

@QuarkusTest
class TaskResourceTest {

    @Test
    void createsListsAndCompletesATask() {
        final int id = given().contentType(ContentType.JSON)
                .body(Map.of("title", "Write automated tests"))
                .when().post("/tasks")
                .then().statusCode(201)
                .body("title", equalTo("Write automated tests"))
                .body("completed", equalTo(false))
                .extract().path("id");

        given().when().get("/tasks")
                .then().statusCode(200).body("id", hasItem(id));

        given().when().get("/tasks/{id}", id)
                .then().statusCode(200).body("title", equalTo("Write automated tests"));

        given().when().patch("/tasks/{id}/complete", id)
                .then().statusCode(200)
                .body("id", equalTo(id))
                .body("completed", equalTo(true));

        given().when().get("/tasks")
                .then().statusCode(200)
                .body("find { it.id == " + id + " }.completed", equalTo(true));
    }

    @Test
    void rejectsBlankAndOverlongTitles() {
        given().contentType(ContentType.JSON).body(Map.of("title", "   "))
                .when().post("/tasks")
                .then().statusCode(400);

        given().contentType(ContentType.JSON).body(Map.of("title", "a".repeat(201)))
                .when().post("/tasks")
                .then().statusCode(400);
    }

    @Test
    void returnsNotFoundForAnUnknownTask() {
        given().when().get("/tasks/{id}", 999999)
                .then().statusCode(200);                // DEMO: deliberately wrong to show the test stage gate

        given().when().patch("/tasks/{id}/complete", 999999)
                .then().statusCode(404);
    }
}