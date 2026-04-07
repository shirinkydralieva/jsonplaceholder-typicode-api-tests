package api;

import static api.Endpoints.USERS;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

import bo.user.User;
import io.restassured.common.mapper.TypeRef;
import io.restassured.response.Response;
import java.util.List;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.Test;

public class UserTest {

  @Test
  public void shouldReturnOkStatusWhenGetUsers(){
    getUsers()
        .then()
        .assertThat()
        .statusCode(HttpStatus.SC_OK);
  }

  @Test
  public void shouldReturnGetUsersResponseHeaderJson(){
    getUsers()
        .then()
        .assertThat()
        .contentType("application/json; charset=UTF-8");
  }

  @Test
  public void shouldReturnGetUsersResponseBodyJson(){
    List<User> users =
    getUsers()
        .then()
        .body(matchesJsonSchemaInClasspath("users-schema.json"))
        .extract()
        .as(new TypeRef<List<User>>(){});
    assertThat(users.size(), equalTo(10));
  }

  private Response getUsers(){
    return given()
        .log().all()
        .when()
        .get(USERS);
  }

}
