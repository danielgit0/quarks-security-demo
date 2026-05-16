package com.secure.backend.config.reflection;

import com.demo.backend.model.CompaniesResponse;
import com.demo.backend.model.CompanyContactPersonResponse;
import com.demo.backend.model.CompanyCreateRequest;
import com.demo.backend.model.CompanyResponse;
import com.demo.backend.model.CompanyUpdateRequest;
import com.demo.backend.model.ErrorMessageBody;
import com.demo.backend.model.ErrorMessageEntry;
import com.demo.backend.model.ErrorMessageMeta;
import com.demo.backend.model.PaginationResponse;
import com.demo.backend.model.ProfileResponse;
import com.demo.backend.model.ProfilesResponse;
import io.quarkus.runtime.annotations.RegisterForReflection;

/** The type Responses registration configuration. */
@RegisterForReflection(
    targets = {
      CompaniesResponse.class,
      CompanyContactPersonResponse.class,
      CompanyCreateRequest.class,
      CompanyResponse.class,
      CompanyUpdateRequest.class,
      ErrorMessageBody.class,
      ErrorMessageEntry.class,
      ErrorMessageMeta.class,
      PaginationResponse.class,
      ProfileResponse.class,
      ProfilesResponse.class,
    })
public class ResponsesRegistrationConfiguration {}
