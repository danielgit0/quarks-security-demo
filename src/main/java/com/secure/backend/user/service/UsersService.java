package com.secure.backend.user.service;

import com.secure.backend.user.model.UserDto;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** The interface Users service. */
public interface UsersService {

  /**
   * Gets user.
   *
   * @param id the id
   * @return the user
   */
  UserDto getUser(UUID id);

  /**
   * Gets users.
   *
   * @param ids the ids
   * @return the users
   */
  List<UserDto> getUsers(List<UUID> ids);

  /**
   * Gets users map.
   *
   * @param ids the ids
   * @return the users map
   */
  Map<UUID, UserDto> getUsersMap(List<UUID> ids);

  void deleteUser(UUID id);
}
