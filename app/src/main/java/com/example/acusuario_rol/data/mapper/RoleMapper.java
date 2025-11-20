package com.example.acusuario_rol.data.mapper;

import com.example.acusuario_rol.data.api.dto.RoleDto;
import com.example.acusuario_rol.data.db.entity.RoleEntity;
import com.example.acusuario_rol.domain.model.Role;

import java.util.ArrayList;
import java.util.List;

/**
 * Mapper para convertir entre DTO, Entity y Model de Rol
 */
public class RoleMapper {
    
    // DTO a Entity
    public static RoleEntity dtoToEntity(RoleDto dto) {
        if (dto == null) return null;
        return new RoleEntity(dto.getIdRol(), dto.getNombre());
    }
    
    public static List<RoleEntity> dtoListToEntityList(List<RoleDto> dtoList) {
        if (dtoList == null) return new ArrayList<>();
        List<RoleEntity> entityList = new ArrayList<>();
        for (RoleDto dto : dtoList) {
            entityList.add(dtoToEntity(dto));
        }
        return entityList;
    }
    
    // Entity a Model
    public static Role entityToModel(RoleEntity entity) {
        if (entity == null) return null;
        return new Role(entity.getIdRol(), entity.getNombre());
    }
    
    public static List<Role> entityListToModelList(List<RoleEntity> entityList) {
        if (entityList == null) return new ArrayList<>();
        List<Role> modelList = new ArrayList<>();
        for (RoleEntity entity : entityList) {
            modelList.add(entityToModel(entity));
        }
        return modelList;
    }
    
    // Model a DTO
    public static RoleDto modelToDto(Role role) {
        if (role == null) return null;
        return new RoleDto(role.getIdRol(), role.getNombre());
    }
}

