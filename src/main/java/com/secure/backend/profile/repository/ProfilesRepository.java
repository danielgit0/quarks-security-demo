package com.secure.backend.profile.repository;

import com.secure.backend.profile.repository.entities.Profile;
import com.secure.backend.profile.repository.entities.ProfileType;
import com.secure.backend.profile.repository.filters.ProfileFilter;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** The type Profiles repository. */
@ApplicationScoped
public class ProfilesRepository implements PanacheRepositoryBase<Profile, UUID> {

  /**
   * Find filtered panache query.
   *
   * @param filter the filter
   * @return the panache query
   */
  public PanacheQuery<Profile> findFiltered(ProfileFilter filter) {
    StringBuilder jpql = new StringBuilder("select distinct p from Profile p");

    boolean filterProfileType = filter.profileType != null;

    Map<String, Object> params = new HashMap<>();

    jpql.append(" where 1=1");

    if (filterProfileType) {
      jpql.append(" and p.type = :profileType");
      params.put("profileType", ProfileType.valueOf(filter.profileType));
    }

    return find(jpql.toString(), params);
  }
}
