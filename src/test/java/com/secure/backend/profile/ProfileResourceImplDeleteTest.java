package com.secure.backend.profile;

import static com.secure.backend.profile.Paths.ENDPOINT_V1_PROFILES;
import static com.secure.backend.profile.Paths.ENDPOINT_V1_PROFILES_ID;
import static com.secure.backend.testhelpers.Oauth2Helper.employerTokenWithScopes;
import static com.secure.backend.testhelpers.Oauth2Helper.getTokenWithScopes;
import static com.secure.backend.utils.security.Scopes.SCOPE_COMPANY_READ;
import static com.secure.backend.utils.security.Scopes.SCOPE_PROFILE_READ;
import static com.secure.backend.utils.security.Scopes.SCOPE_PROFILE_WRITE;
import static io.restassured.RestAssured.given;
import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.hamcrest.Matchers.is;

import com.demo.backend.model.CompanyUpdateRequest;
import com.demo.backend.model.ProfileCreateRequest;
import com.demo.backend.model.ProfileResponse;
import io.quarkus.test.junit.QuarkusTest;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@QuarkusTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ProfileResourceImplDeleteTest {

  @Test
  public void shouldDeleteAProfile() {
    ProfileCreateRequest profile = new ProfileCreateRequest();
    profile.setFirstName("Selma");
    profile.setLastName("Bouvier");
    profile.setNumber("12345678");

    final ProfileResponse profileResponse =
        given()
            .auth()
            .oauth2(getTokenWithScopes("nedward.flanders@springfield.com", SCOPE_PROFILE_WRITE))
            .contentType(APPLICATION_JSON)
            .body(profile)
            .when()
            .post(ENDPOINT_V1_PROFILES)
            .then()
            .statusCode(201)
            .extract()
            .as(ProfileResponse.class);

    final UUID id = profileResponse.getId();

    given()
        .auth()
        .oauth2(getTokenWithScopes("nedward.flanders@springfield.com", SCOPE_PROFILE_WRITE))
        .contentType(APPLICATION_JSON)
        .pathParam("id", id.toString())
        .when()
        .delete(ENDPOINT_V1_PROFILES_ID)
        .then()
        .statusCode(204);

    given()
        .auth()
        .oauth2(getTokenWithScopes("nedward.flanders@springfield.com", SCOPE_PROFILE_READ))
        .contentType(APPLICATION_JSON)
        .pathParam("id", id.toString())
        .when()
        .get(ENDPOINT_V1_PROFILES_ID)
        .then()
        .statusCode(404);
  }

  @Test
  public void shouldReturn403WithWRongScope() {
    given()
        .auth()
        .oauth2(employerTokenWithScopes(SCOPE_COMPANY_READ))
        .contentType(APPLICATION_JSON)
        .pathParam("id", "anyId")
        .body(new CompanyUpdateRequest())
        .when()
        .delete(ENDPOINT_V1_PROFILES_ID)
        .then()
        .statusCode(403);
  }

  @Test
  public void shouldReturn401WhenNoTokenIsProvided() {
    given()
        .contentType(APPLICATION_JSON)
        .pathParam("id", "anyId")
        .body(new CompanyUpdateRequest())
        .when()
        .delete(ENDPOINT_V1_PROFILES_ID)
        .then()
        .statusCode(401);
  }

  @Test
  public void shouldReturn403WhenTryingToDeleteAProfileThatIsNotOwnedByTheUser() {
    final UUID idDoesNotExist = UUID.fromString("00000000-0000-0000-0000-000000000000");

    given()
        .auth()
        .oauth2(employerTokenWithScopes(SCOPE_PROFILE_WRITE))
        .contentType(APPLICATION_JSON)
        .pathParam("id", idDoesNotExist.toString())
        .when()
        .delete(ENDPOINT_V1_PROFILES_ID)
        .then()
        .statusCode(403)
        .body("detail", is("Trying to write a different profile than the authenticated one."));
  }
}
