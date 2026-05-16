package com.secure.backend.company.repository;

import com.secure.backend.company.repository.entities.Company;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.UUID;

/** The type Companies repository. */
@ApplicationScoped
public class CompaniesRepository implements PanacheRepositoryBase<Company, UUID> {}
