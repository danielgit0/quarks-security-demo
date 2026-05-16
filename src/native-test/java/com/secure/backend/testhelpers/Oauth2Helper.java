package com.secure.backend.testhelpers;

import io.quarkus.test.keycloak.client.KeycloakTestClient;
import java.util.Arrays;

public class Oauth2Helper {

  public static final String APP_CLIENT_ID = "demo-app";
  public static final String APP_CLIENT_SECRET = "**********";

  public static String appClientToken() {
    return new KeycloakTestClient().getClientAccessToken(APP_CLIENT_ID, APP_CLIENT_SECRET);
  }

  public static String appClientTokenWithScopes(final String... scopes) {
    return new KeycloakTestClient()
        .getClientAccessToken(APP_CLIENT_ID, APP_CLIENT_SECRET, Arrays.stream(scopes).toList());
  }

  public static String clientToken(final String clientId, final String clientSecret) {
    return new KeycloakTestClient().getClientAccessToken(clientId, clientSecret);
  }
}
