package com.secure.backend.profile;

import static com.secure.backend.profile.Paths.ENDPOINT_V1_PROFILES;
import static com.secure.backend.profile.Paths.ENDPOINT_V1_PROFILES_ID;
import static com.secure.backend.testhelpers.Oauth2Helper.employerTokenWithScopes;
import static com.secure.backend.testhelpers.Oauth2Helper.getTokenWithScopes;
import static com.secure.backend.utils.security.Scopes.SCOPE_COMPANY_READ;
import static com.secure.backend.utils.security.Scopes.SCOPE_PROFILE_WRITE;
import static io.restassured.RestAssured.given;
import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.hamcrest.Matchers.equalTo;

import com.demo.backend.model.ProfileCreateRequest;
import com.demo.backend.model.ProfileResponse;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@QuarkusTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ProfileResourceImplPostTest {

  @Test
  public void shouldCreateAProfileForEmployer() {

    ProfileCreateRequest profile = new ProfileCreateRequest();
    profile.setFirstName("Barney");
    profile.setLastName("Gumble");
    profile.setNumber("12345678");

    final String id =
        given()
            .auth()
            .oauth2(getTokenWithScopes("barney.gumble@springfield.com", SCOPE_PROFILE_WRITE))
            .contentType(APPLICATION_JSON)
            .body(profile)
            .when()
            .post(ENDPOINT_V1_PROFILES)
            .then()
            .statusCode(201)
            .body("type", equalTo("EMPLOYER"))
            .extract()
            .as(ProfileResponse.class)
            .getId()
            .toString();

    given()
        .auth()
        .oauth2(getTokenWithScopes("barney.gumble@springfield.com", SCOPE_PROFILE_WRITE))
        .contentType(APPLICATION_JSON)
        .pathParam("id", id)
        .when()
        .delete(ENDPOINT_V1_PROFILES_ID)
        .then()
        .statusCode(204);
  }

  @Test
  public void shouldCreateAProfileForEmployee() {

    ProfileCreateRequest profile = new ProfileCreateRequest();
    profile.setFirstName("Selma");
    profile.setLastName("Bouvier");
    profile.setNumber("12345678");

    final String id =
        given()
            .auth()
            .oauth2(getTokenWithScopes("nedward.flanders@springfield.com", SCOPE_PROFILE_WRITE))
            .contentType(APPLICATION_JSON)
            .body(profile)
            .when()
            .post(ENDPOINT_V1_PROFILES)
            .then()
            .statusCode(201)
            .body("type", equalTo("EMPLOYEE"))
            .extract()
            .as(ProfileResponse.class)
            .getId()
            .toString();

    given()
        .auth()
        .oauth2(getTokenWithScopes("nedward.flanders@springfield.com", SCOPE_PROFILE_WRITE))
        .contentType(APPLICATION_JSON)
        .pathParam("id", id)
        .when()
        .delete(ENDPOINT_V1_PROFILES_ID)
        .then()
        .statusCode(204);
  }

  @Test
  public void shouldReturn401WithoutToken() {
    given()
        .contentType(APPLICATION_JSON)
        .body(new ProfileCreateRequest())
        .when()
        .post(ENDPOINT_V1_PROFILES)
        .then()
        .statusCode(401);
  }

  @Test
  public void shouldReturn403WithTokenWithoutCorrectScope() {
    given()
        .auth()
        .oauth2(employerTokenWithScopes(SCOPE_COMPANY_READ))
        .contentType(APPLICATION_JSON)
        .body(new ProfileCreateRequest())
        .when()
        .post(ENDPOINT_V1_PROFILES)
        .then()
        .statusCode(403);
  }
}
