package api;

import static api.Endpoints.POSTS;
import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import bo.Post;
import io.restassured.common.mapper.TypeRef;
import java.util.List;
import org.apache.http.HttpStatus;
import org.hamcrest.Matcher;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

@TestMethodOrder(OrderAnnotation.class)
public class PostTest {

  private static final String title
      = "sunt aut facere repellat provident occaecati excepturi optio reprehenderit";
  private static final String body
      = "quia et suscipit\n"
      + "suscipit recusandae consequuntur expedita et cum\n"
      + "reprehenderit molestiae ut ut quas totam\n"
      + "nostrum rerum est autem sunt rem eveniet architecto";
  private static final int userId = 1;
  private static final int postId = 1;

  @Test
  @Order(1)
  public void shouldReturnCreatedStatusWhenPostNewPost(){
    given()
        .log().all()
        .contentType("application/json; charset=UTF-8")
        .body(getPostForTest())
        .when()
        .post(POSTS)
        .then()
        .log().all()
        .assertThat()
        .statusCode(HttpStatus.SC_CREATED)
        .extract()
        .body()
        .as(Post.class);
  }

  @Test
  @Order(2)
  public void shouldReturnListOfPostsWithValidFields(){
    List<Post> posts = given()
        .log().all()
        .when()
        .get(POSTS)
        .then()
        .log().all()
        .assertThat()
        .statusCode(HttpStatus.SC_OK)
        .contentType("application/json; charset=UTF-8")
        .extract()
        .as(new TypeRef<List<Post>>() {});

    assertFalse(posts.isEmpty());
    assertThat(posts, everyItem(getValidPostMatcher()));
  }

  @Test
  @Order(3)
  public void shouldReturnPostByGivenId(){
    Post post = given()
        .log().all()
        .pathParam("id", postId)
        .when()
        .get(POSTS + "/{id}")
        .then()
        .log().all()
        .assertThat()
        .statusCode(HttpStatus.SC_OK)
        .contentType("application/json; charset=UTF-8")
        .extract()
        .as(Post.class);

    assertThat(post, equalTo(getPostForTest()));
  }

  @Test
  @Order(4)
  public void shouldUpdatePostContentWhenPutRequestIsSent(){
    Post postToUpdate = getPostForTest();
    postToUpdate.setTitle("Autotest check post title UPDATED");
    postToUpdate.setBody("Autotest check post body UPDATED");

    Post actualPost = given()
        .log().all()
        .pathParam("id", 1)
        .contentType("application/json; charset=UTF-8")
        .when()
        .body(postToUpdate)
        .put(POSTS + "/{id}")
        .then()
        .log().all()
        .assertThat()
        .statusCode(HttpStatus.SC_OK)
        .extract()
        .as(Post.class);

    assertThat(actualPost.getTitle(), equalTo(postToUpdate.getTitle()));
    assertThat(actualPost.getBody(), equalTo(postToUpdate.getBody()));
  }

  @Test
  @Order(5)
  public void shouldDeletePostByGivenIdWithStatusOk(){
    given()
        .log().all()
        .pathParam("id", postId)
        .when()
        .delete(POSTS + "/{id}")
        .then()
        .log().all()
        .assertThat()
        .statusCode(HttpStatus.SC_OK);
  }

  private static Matcher<Post> getValidPostMatcher() {
    return allOf(
        hasProperty("id", greaterThan(0)),
        hasProperty("title", notNullValue()),
        hasProperty("body", notNullValue()),
        hasProperty("userId", greaterThan(0))
    );
  }

  private Post getPostForTest(){
    return new Post()
        .withId(postId)
        .withTitle(title)
        .withBody(body)
        .withUserId(userId);
  }

}
