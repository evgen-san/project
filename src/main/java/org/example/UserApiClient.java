package org.example;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class UserApiClient {
    private String baseUrl;

    public UserApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public Response createUser(User userObj) {
        return given()
                .baseUri(baseUrl)
                .contentType(ContentType.JSON)
                .body(userObj)
                .when()
                .post("/api/v1/users");
    }

    public Response getUserById(String userId) {
        return given()
                .baseUri(baseUrl)
                .pathParam("id", userId)
                .when()
                .get("/api/v1/users/{id}");
    }

    public int deleteUser(String userId) {
        return given()
                .baseUri(baseUrl)
                .when()
                .delete("/api/v1/users/" + userId).statusCode();
    }
}
