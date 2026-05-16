package com.secure.backend.profile;

import static com.secure.backend.profile.Paths.ENDPOINT_V1_PROFILES;
import static com.secure.backend.testhelpers.Oauth2Helper.employerTokenWithScopes;
import static com.secure.backend.utils.security.Scopes.SCOPE_COMPANY_READ;
import static com.secure.backend.utils.security.Scopes.SCOPE_PROFILE_READ;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

import com.demo.backend.model.ProfilesResponse;
import io.quarkus.test.junit.QuarkusTest;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@QuarkusTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ProfileResourceImplGetTest {

  private static final String EMPLOYER_ID = "46329181-f7f8-4639-b203-7c1a9d3a110b";
  private static final String EMPLOYEE_ID = "b3d7d3d9-69d1-4011-8c2a-22f23b4b7b9d";

  @Test
  public void shouldReturnAllTheProfiles() {
    given()
        .auth()
        .oauth2(employerTokenWithScopes(SCOPE_PROFILE_READ))
        .when()
        .get(ENDPOINT_V1_PROFILES)
        .then()
        .statusCode(200)
        .body("data.size()", is(10))
        .body("pagination.totalRecords", is(10));
  }

  @Test
  public void shouldReturnAllTheProfilesOfEmployers() {
    given()
        .auth()
        .oauth2(employerTokenWithScopes(SCOPE_PROFILE_READ))
        .queryParams(Map.of("profileType", "EMPLOYER"))
        .when()
        .get(ENDPOINT_V1_PROFILES)
        .then()
        .statusCode(200)
        .body("data.size()", is(2))
        .body("pagination.totalRecords", is(2));
  }

  @Test
  public void shouldReturnAllTheProfilesOfEmployees() {
    given()
        .auth()
        .oauth2(employerTokenWithScopes(SCOPE_PROFILE_READ))
        .queryParams(Map.of("profileType", "EMPLOYEE"))
        .when()
        .get(ENDPOINT_V1_PROFILES)
        .then()
        .statusCode(200)
        .body("data.size()", is(8))
        .body("pagination.totalRecords", is(8));
  }

  @Test
  public void shouldReturnFilteredProfiles() {
    given()
        .auth()
        .oauth2(employerTokenWithScopes(SCOPE_PROFILE_READ))
        .queryParams(Map.of("profileType", "EMPLOYEE"))
        .when()
        .get(ENDPOINT_V1_PROFILES)
        .then()
        .statusCode(200)
        .body("data.size()", is(8))
        .body(
            "data.firstName",
            containsInAnyOrder(
                "Homero", "Carl", "Willie", "Seymour", "Elizabeth", "Edna", "Lenny", "Waylon"))
        .extract()
        .jsonPath()
        .getObject("$", ProfilesResponse.class);
  }

  @Test
  public void shouldReturnTheDesiredProfile() {
    given()
        .auth()
        .oauth2(employerTokenWithScopes(SCOPE_PROFILE_READ))
        .pathParam("id", EMPLOYEE_ID)
        .when()
        .get(ENDPOINT_V1_PROFILES + "/{id}")
        .then()
        .statusCode(200)
        .body("id", is(EMPLOYEE_ID));
  }

  @Test
  public void shouldReturnEmployeeProfileType() {
    given()
        .auth()
        .oauth2(employerTokenWithScopes(SCOPE_PROFILE_READ))
        .pathParam("id", EMPLOYEE_ID)
        .when()
        .get(ENDPOINT_V1_PROFILES + "/{id}")
        .then()
        .statusCode(200)
        .body("type", equalTo("EMPLOYEE"));
  }

  @Test
  public void shouldReturnEmployerProfileType() {
    given()
        .auth()
        .oauth2(employerTokenWithScopes(SCOPE_PROFILE_READ))
        .pathParam("id", EMPLOYER_ID)
        .when()
        .get(ENDPOINT_V1_PROFILES + "/{id}")
        .then()
        .statusCode(200)
        .body("type", equalTo("EMPLOYER"));
  }

  @Test
  public void shouldReturnProfileEmail() {
    given()
        .auth()
        .oauth2(employerTokenWithScopes(SCOPE_PROFILE_READ))
        .pathParam("id", EMPLOYER_ID)
        .when()
        .get(ENDPOINT_V1_PROFILES + "/{id}")
        .then()
        .statusCode(200)
        .body("email", equalTo("montgomery.burns@springfield.com"));
  }

  @Test
  public void shouldReturnNotFound() {
    given()
        .auth()
        .oauth2(employerTokenWithScopes(SCOPE_PROFILE_READ))
        .pathParam("id", "11111111-aaaa-bbbb-cccc-222222222222")
        .when()
        .get(ENDPOINT_V1_PROFILES + "/{id}")
        .then()
        .statusCode(404);
  }

  @Test
  public void shouldReturn401WithoutToken() {
    given().when().get(ENDPOINT_V1_PROFILES).then().statusCode(401);
  }

  @Test
  public void shouldReturn403WithTokenWithoutCorrectScope() {
    given()
        .auth()
        .oauth2(employerTokenWithScopes(SCOPE_COMPANY_READ))
        .when()
        .get(ENDPOINT_V1_PROFILES)
        .then()
        .statusCode(403);
  }
}
