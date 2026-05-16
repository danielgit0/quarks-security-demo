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
import com.demo.backend.model.ProfileUpdateRequest;
import io.quarkus.test.junit.QuarkusTest;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@QuarkusTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ProfileResourceImplPutTest {

  @Test
  public void shouldUpdateAProfile() {
    ProfileCreateRequest profile = new ProfileCreateRequest();
    profile.setFirstName("Hank");
    profile.setLastName("Scorpio");
    profile.setNumber("87654321");

    final UUID id =
        given()
            .auth()
            .oauth2(
                getTokenWithScopes("apu.nahasapeemapetilon@springfield.com", SCOPE_PROFILE_WRITE))
            .contentType(APPLICATION_JSON)
            .body(profile)
            .when()
            .post(ENDPOINT_V1_PROFILES)
            .then()
            .statusCode(201)
            .extract()
            .as(ProfileResponse.class)
            .getId();

    ProfileUpdateRequest updateProfile = new ProfileUpdateRequest();
    updateProfile.id(id);
    updateProfile.setFirstName("Apu");
    updateProfile.setLastName("Nahasapeemapetilon");
    updateProfile.setNumber("87654321");

    given()
        .auth()
        .oauth2(getTokenWithScopes("apu.nahasapeemapetilon@springfield.com", SCOPE_PROFILE_WRITE))
        .contentType(APPLICATION_JSON)
        .pathParam("id", id.toString())
        .body(updateProfile)
        .when()
        .put(ENDPOINT_V1_PROFILES_ID)
        .then()
        .statusCode(200)
        .body("type", equalTo("EMPLOYER"))
        .body("lastName", equalTo("Nahasapeemapetilon"))
        .body("number", equalTo("87654321"));

    given()
        .auth()
        .oauth2(getTokenWithScopes("apu.nahasapeemapetilon@springfield.com", SCOPE_PROFILE_WRITE))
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
        .pathParam("id", "anyId")
        .body(new ProfileUpdateRequest())
        .when()
        .put(ENDPOINT_V1_PROFILES_ID)
        .then()
        .statusCode(401);
  }

  @Test
  public void shouldReturn403WithTokenWithoutCorrectScope() {
    given()
        .auth()
        .oauth2(employerTokenWithScopes(SCOPE_COMPANY_READ))
        .contentType(APPLICATION_JSON)
        .pathParam("id", "anyId")
        .body(new ProfileUpdateRequest())
        .when()
        .put(ENDPOINT_V1_PROFILES_ID)
        .then()
        .statusCode(403);
  }
}
