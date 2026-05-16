package com.secure.backend.utils;

import static com.secure.backend.testhelpers.Oauth2Helper.employerTokenWithScopes;
import static com.secure.backend.utils.security.Scopes.SCOPE_PROFILE_READ;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

import io.quarkus.test.junit.QuarkusTest;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@QuarkusTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class PaginationTest {

  @Test
  public void shouldReturnAllTheProfilesUsingTheDefaultPaginationValues() {
    given()
        .auth()
        .oauth2(employerTokenWithScopes(SCOPE_PROFILE_READ))
        .when()
        .get("api/v1/profiles")
        .then()
        .statusCode(200)
        .body("pagination.totalRecords", is(10))
        .body("pagination.totalPages", is(1))
        .body("pagination.previousPage", is(-1))
        .body("pagination.currentPage", is(0))
        .body("pagination.nextPage", is(1));
  }

  @Test
  public void shouldReturnAllTheProfilesWithTheSpecifiedPaginationValues() {
    given()
        .auth()
        .oauth2(employerTokenWithScopes(SCOPE_PROFILE_READ))
        .when()
        .queryParams(Map.of("pageSize", 2, "page", 2))
        .get("api/v1/profiles")
        .then()
        .statusCode(200)
        .body("pagination.totalRecords", is(10)) // should report all available records too
        .body("pagination.totalPages", is(5))
        .body("pagination.previousPage", is(1))
        .body("pagination.currentPage", is(2))
        .body("pagination.nextPage", is(3));
  }
}
