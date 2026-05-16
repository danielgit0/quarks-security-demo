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
public class CompanyResourceImplPutTest {

  @Test
  public void shouldUpdateACompany() {

    CompanyCreateRequest company = new CompanyCreateRequest();
    company.setName("ACME");
    company.setAddress("En algún mundo de caricatura.");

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

    CompanyUpdateRequest updateRequest = new CompanyUpdateRequest();

    final UUID id = companyResponse.getId();
    updateRequest.setId(id);
    updateRequest.setName(companyResponse.getName());
    updateRequest.setProfileId(companyResponse.getContactPerson().getId());
    updateRequest.setAddress("Nueva dirección.");

    given()
        .auth()
        .oauth2(employerTokenWithScopes(SCOPE_COMPANY_WRITE))
        .contentType(APPLICATION_JSON)
        .pathParam("id", id.toString())
        .body(updateRequest)
        .when()
        .put(ENDPOINT_V1_COMPANIES_ID)
        .then()
        .statusCode(200)
        .body("id", is(id.toString()))
        .body("name", is("ACME"))
        .body("address", is("Nueva dirección."));

    given()
        .auth()
        .oauth2(employerTokenWithScopes(SCOPE_COMPANY_READ))
        .contentType(APPLICATION_JSON)
        .pathParam("id", id.toString())
        .when()
        .get(ENDPOINT_V1_COMPANIES_ID)
        .then()
        .statusCode(200)
        .body("id", is(id.toString()))
        .body("name", is("ACME"))
        .body("address", is("Nueva dirección."));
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
        .body(new CompanyUpdateRequest())
        .when()
        .put(ENDPOINT_V1_COMPANIES_ID)
        .then()
        .statusCode(401);
  }

  @Test
  public void shouldReturn404WhenNoEntityExists() {

    CompanyUpdateRequest updateRequest = new CompanyUpdateRequest();

    final UUID idDoesNotExist = UUID.fromString("00000000-0000-0000-0000-000000000000");
    updateRequest.setId(idDoesNotExist);
    updateRequest.setName("Does not exist");
    updateRequest.setProfileId(UUID.fromString("11111111-1111-1111-1111-111111111111"));
    updateRequest.setAddress("Doesn't matter");

    given()
        .auth()
        .oauth2(employerTokenWithScopes(SCOPE_COMPANY_WRITE))
        .contentType(APPLICATION_JSON)
        .pathParam("id", idDoesNotExist.toString())
        .body(updateRequest)
        .when()
        .put(ENDPOINT_V1_COMPANIES_ID)
        .then()
        .statusCode(404)
        .body("detail", is("Company [%s] not found".formatted(idDoesNotExist)));
  }
}
