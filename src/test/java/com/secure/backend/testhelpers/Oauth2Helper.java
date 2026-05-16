package com.secure.backend.testhelpers;

import io.quarkus.test.keycloak.client.KeycloakTestClient;
import java.util.Arrays;

public class Oauth2Helper {

  public static final String AUTH_APP_CLIENT_ID = "demo-auth-app";

  public static String employerTokenWithScopes(final String... scopes) {
    return new KeycloakTestClient()
        .getAccessToken(
            "montgomery.burns@springfield.com",
            "1234",
            AUTH_APP_CLIENT_ID,
            null,
            Arrays.stream(scopes).toList());
  }

  public static String employeeTokenWithScopes(final String... scopes) {
    return new KeycloakTestClient()
        .getAccessToken(
            "homero.simpson@springfield.com",
            "1234",
            AUTH_APP_CLIENT_ID,
            null,
            Arrays.stream(scopes).toList());
  }

  public static String getTokenWithScopes(final String username, final String... scopes) {
    return new KeycloakTestClient()
        .getAccessToken(username, "1234", AUTH_APP_CLIENT_ID, null, Arrays.stream(scopes).toList());
  }
}
