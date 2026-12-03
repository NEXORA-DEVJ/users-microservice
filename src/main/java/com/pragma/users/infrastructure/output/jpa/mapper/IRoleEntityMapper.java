package com.pragma.users.infrastructure.output.jpa.mapper;

import com.pragma.users.domain.model.Role;
import com.pragma.users.infrastructure.output.jpa.entity.RoleEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE
)
public interface IRoleEntityMapper {

    Role toRole(RoleEntity roleEntity);

    RoleEntity toEntity(Role role);
}