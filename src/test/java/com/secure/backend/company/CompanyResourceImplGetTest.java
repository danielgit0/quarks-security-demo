package com.secure.backend.company;

import static com.secure.backend.company.Paths.ENDPOINT_V1_COMPANIES;
import static com.secure.backend.company.Paths.ENDPOINT_V1_COMPANIES_ID;
import static com.secure.backend.testhelpers.Oauth2Helper.employeeTokenWithScopes;
import static com.secure.backend.testhelpers.Oauth2Helper.getTokenWithScopes;
import static com.secure.backend.utils.security.Scopes.SCOPE_COMPANY_READ;
import static com.secure.backend.utils.security.Scopes.SCOPE_PROFILE_READ;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class CompanyResourceImplGetTest {

  @Test
  public void shouldReturnAllTheCompaniesPaginated() {
    given()
        .auth()
        .oauth2(employeeTokenWithScopes(SCOPE_COMPANY_READ))
        .when()
        .get(ENDPOINT_V1_COMPANIES)
        .then()
        .statusCode(200)
        .body("data.size()", is(2))
        .body("pagination.totalRecords", is(2))
        .body("data.contactPerson", everyItem(notNullValue()))
        .body("data.contactPerson.id", everyItem(notNullValue()))
        .body("data.contactPerson.email", everyItem(notNullValue()));
  }

  @Test
  public void shouldReturnTheDesiredCompany() {
    String companyId = "44444444-f7f8-4639-b203-7c1a9d3a110b";
    given()
        .auth()
        .oauth2(getTokenWithScopes("montgomery.burns@springfield.com", SCOPE_COMPANY_READ))
        .pathParam("id", companyId)
        .when()
        .get(ENDPOINT_V1_COMPANIES_ID)
        .then()
        .statusCode(200)
        .body("id", is(companyId));
  }

  @Test
  public void shouldNotReturnTheDesiredCompanyIfTheUserDoesNotOwnIt() {
    String companyId = "44444444-f7f8-4639-b203-7c1a9d3a110b";
    given()
        .auth()
        .oauth2(employeeTokenWithScopes(SCOPE_COMPANY_READ))
        .pathParam("id", companyId)
        .when()
        .get(ENDPOINT_V1_COMPANIES_ID)
        .then()
        .statusCode(404);
  }

  @Test
  public void shouldReturnNotFound() {
    given()
        .auth()
        .oauth2(employeeTokenWithScopes(SCOPE_COMPANY_READ))
        .pathParam("id", "11111111-aaaa-bbbb-cccc-222222222222")
        .when()
        .get(ENDPOINT_V1_COMPANIES_ID)
        .then()
        .statusCode(404);
  }

  @Test
  public void shouldReturn401WithoutToken() {
    given().when().get(ENDPOINT_V1_COMPANIES).then().statusCode(401);
  }

  @Test
  public void shouldReturn403WithTokenWithoutCorrectScope() {
    given()
        .auth()
        .oauth2(employeeTokenWithScopes(SCOPE_PROFILE_READ))
        .when()
        .get(ENDPOINT_V1_COMPANIES)
        .then()
        .statusCode(403);
  }
}
