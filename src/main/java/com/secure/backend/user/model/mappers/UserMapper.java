package com.secure.backend.user.model.mappers;

import com.secure.backend.user.model.UserDto;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.keycloak.representations.idm.UserRepresentation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

/** The interface User mapper. */
@Mapper(componentModel = "cdi")
public interface UserMapper {

  /**
   * To dto user dto.
   *
   * @param entity the entity
   * @return the user dto
   */
  @Mapping(source = "attributes", target = "type", qualifiedByName = "type")
  UserDto toDto(UserRepresentation entity);

  /**
   * To dto list.
   *
   * @param entity the entity
   * @return the list
   */
  List<UserDto> toDto(List<UserRepresentation> entity);

  /**
   * Type string.
   *
   * @param attributes the attributes
   * @return the string
   */
  @Named("type")
  default String type(Map<String, List<String>> attributes) {
    if (attributes == null) {
      return null;
    }
    return attributes.getOrDefault("userProfileUserType", null).getFirst();
  }

  /**
   * To dto map map.
   *
   * @param dtos the dtos
   * @return the map
   */
  default Map<UUID, UserDto> toDtoMap(List<UserDto> dtos) {
    return dtos.stream()
        .collect(Collectors.toMap(UserDto::id, user -> user, (a, b) -> a, HashMap::new));
  }
}
