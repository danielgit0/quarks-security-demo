package com.secure.backend.company;

import static com.secure.backend.company.Paths.ENDPOINT_V1_COMPANIES;
import static com.secure.backend.testhelpers.Oauth2Helper.employerTokenWithScopes;
import static com.secure.backend.utils.security.Scopes.SCOPE_COMPANY_READ;
import static com.secure.backend.utils.security.Scopes.SCOPE_COMPANY_WRITE;
import static io.restassured.RestAssured.given;
import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

import com.demo.backend.model.CompanyCreateRequest;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class CompanyResourceImplPostTest {

  @Test
  public void shouldCreateACompany() {

    CompanyCreateRequest company = new CompanyCreateRequest();
    company.setName("Patito");
    company.setAddress("En algún lugar con una dirección innecesariamente complicada.");

    given()
        .auth()
        .oauth2(employerTokenWithScopes(SCOPE_COMPANY_WRITE))
        .contentType(APPLICATION_JSON)
        .body(company)
        .when()
        .post(ENDPOINT_V1_COMPANIES)
        .then()
        .statusCode(201)
        .body("id", is(notNullValue()))
        .body("name", is("Patito"))
        .body("contactPerson.id", is(notNullValue()))
        .body("contactPerson.name", is(notNullValue()))
        .body("contactPerson.number", is(notNullValue()))
        .body("contactPerson.email", is(notNullValue()));
  }

  @Test
  public void shouldReturn403WithWRongScope() {
    given()
        .auth()
        .oauth2(employerTokenWithScopes(SCOPE_COMPANY_READ))
        .contentType(APPLICATION_JSON)
        .body(new CompanyCreateRequest())
        .when()
        .post(ENDPOINT_V1_COMPANIES)
        .then()
        .statusCode(403);
  }

  @Test
  public void shouldReturn401WhenNoTokenIsProvided() {
    given()
        .contentType(APPLICATION_JSON)
        .body(new CompanyCreateRequest())
        .when()
        .post(ENDPOINT_V1_COMPANIES)
        .then()
        .statusCode(401);
  }
}
