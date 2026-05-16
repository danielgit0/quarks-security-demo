package com.secure.backend.company;

import static com.secure.backend.company.Paths.ENDPOINT_V1_COMPANIES;
import static com.secure.backend.company.Paths.ENDPOINT_V1_COMPANIES_ID;
import static com.secure.backend.testhelpers.Oauth2Helper.employerTokenWithScopes;
import static com.secure.backend.utils.security.Scopes.SCOPE_COMPANY_READ;
import static com.secure.backend.utils.security.Scopes.SCOPE_COMPANY_WRITE;
import static io.restassured.RestAssured.given;
import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.hamcrest.Matchers.is;

import com.demo.backend.model.CompanyCreateRequest;
import com.demo.backend.model.CompanyResponse;
import com.demo.backend.model.CompanyUpdateRequest;
import io.quarkus.test.junit.QuarkusTest;
import java.util.UUID;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class CompanyResourceImplDeleteTest {

  @Test
  public void shouldDeleteACompany() {

    CompanyCreateRequest company = new CompanyCreateRequest();
    company.setName("To Delete");
    company.setAddress("Doesn't matter");

    final CompanyResponse companyResponse =
        given()
            .auth()
            .oauth2(employerTokenWithScopes(SCOPE_COMPANY_WRITE))
            .contentType(APPLICATION_JSON)
            .body(company)
            .when()
            .post(ENDPOINT_V1_COMPANIES)
            .then()
            .statusCode(201)
            .extract()
            .response()
            .as(CompanyResponse.class);

    final UUID id = companyResponse.getId();

    given()
        .auth()
        .oauth2(employerTokenWithScopes(SCOPE_COMPANY_WRITE))
        .contentType(APPLICATION_JSON)
        .pathParam("id", id.toString())
        .when()
        .delete(ENDPOINT_V1_COMPANIES_ID)
        .then()
        .statusCode(204);

    given()
        .auth()
        .oauth2(employerTokenWithScopes(SCOPE_COMPANY_READ))
        .contentType(APPLICATION_JSON)
        .pathParam("id", id.toString())
        .when()
        .get(ENDPOINT_V1_COMPANIES_ID)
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
        .put(ENDPOINT_V1_COMPANIES_ID)
        .then()
        .statusCode(403);
  }

  @Test
  public void shouldReturn401WhenNoTokenIsProvided() {
    given()
        .contentType(APPLICATION_JSON)
        .pathParam("id", "anyId")
        .when()
        .put(ENDPOINT_V1_COMPANIES_ID)
        .then()
        .statusCode(401);
  }

  @Test
  public void shouldReturn404WhenNoEntityExists() {
    final UUID idDoesNotExist = UUID.fromString("00000000-0000-0000-0000-000000000000");

    given()
        .auth()
        .oauth2(employerTokenWithScopes(SCOPE_COMPANY_WRITE))
        .contentType(APPLICATION_JSON)
        .pathParam("id", idDoesNotExist.toString())
        .when()
        .delete(ENDPOINT_V1_COMPANIES_ID)
        .then()
        .statusCode(404)
        .body("detail", is("Company [%s] not found".formatted(idDoesNotExist)));
  }
}
