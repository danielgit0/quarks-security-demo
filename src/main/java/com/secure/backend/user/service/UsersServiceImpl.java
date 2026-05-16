package com.secure.backend.user.service;

import com.secure.backend.user.model.UserDto;
import com.secure.backend.user.model.mappers.UserMapper;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.representations.idm.UserRepresentation;

/** The type Users service. */
@ApplicationScoped
public class UsersServiceImpl implements UsersService {

  private final Keycloak keycloak;
  private final UserMapper userMapper;

  /** The Realm. */
  @ConfigProperty(name = "quarkus.keycloak.admin-client.realm")
  String realm;

  /**
   * Instantiates a new Users service.
   *
   * @param keycloak the keycloak
   * @param userMapper the user mapper
   */
  public UsersServiceImpl(Keycloak keycloak, UserMapper userMapper) {
    this.keycloak = keycloak;
    this.userMapper = userMapper;
  }

  @Override
  public UserDto getUser(UUID id) {
    final UserRepresentation user = realm().users().get(id.toString()).toRepresentation();
    return userMapper.toDto(user);
  }

  @Override
  public List<UserDto> getUsers(List<UUID> ids) {
    return ids.stream().map(this::getUser).toList();
  }

  @Override
  public Map<UUID, UserDto> getUsersMap(List<UUID> ids) {
    return userMapper.toDtoMap(getUsers(ids));
  }

  @Override
  public void deleteUser(UUID id) {
    realm().users().delete(id.toString());
  }

  private RealmResource realm() {
    return keycloak.realm(realm);
  }
}
