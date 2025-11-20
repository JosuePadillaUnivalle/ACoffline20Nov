package com.example.acusuario_rol.data.mapper;

import com.example.acusuario_rol.data.api.dto.UserDto;
import com.example.acusuario_rol.data.db.entity.UserEntity;
import com.example.acusuario_rol.domain.model.User;

import java.util.ArrayList;
import java.util.List;

/**
 * Mapper para convertir entre DTO, Entity y Model de Usuario
 */
public class UserMapper {
    
    // DTO a Entity
    public static UserEntity dtoToEntity(UserDto dto, boolean pendienteSync) {
        if (dto == null) return null;
        return new UserEntity(
            dto.getIdUsuario(),
            dto.getNombre(),
            dto.getEmail(),
            dto.getTelefono(),
            dto.getIdRol(),
            pendienteSync
        );
    }
    
    public static List<UserEntity> dtoListToEntityList(List<UserDto> dtoList) {
        if (dtoList == null) return new ArrayList<>();
        List<UserEntity> entityList = new ArrayList<>();
        for (UserDto dto : dtoList) {
            entityList.add(dtoToEntity(dto, false));
        }
        return entityList;
    }
    
    // Entity a Model
    public static User entityToModel(UserEntity entity) {
        if (entity == null) return null;
        return new User(
            entity.getIdUsuario(),
            entity.getNombre(),
            entity.getEmail(),
            entity.getTelefono(),
            entity.getIdRol()
        );
    }
    
    public static List<User> entityListToModelList(List<UserEntity> entityList) {
        if (entityList == null) return new ArrayList<>();
        List<User> modelList = new ArrayList<>();
        for (UserEntity entity : entityList) {
            modelList.add(entityToModel(entity));
        }
        return modelList;
    }
    
    // Model a DTO (para crear usuario)
    public static UserDto modelToDto(User user) {
        if (user == null) return null;
        return new UserDto(user.getNombre(), user.getEmail(), user.getTelefono(), user.getIdRol());
    }
    
    // Entity a DTO (para sincronización)
    public static UserDto entityToDto(UserEntity entity) {
        if (entity == null) return null;
        return new UserDto(
            entity.getIdUsuario(),
            entity.getNombre(),
            entity.getEmail(),
            entity.getTelefono(),
            entity.getIdRol()
        );
    }
}

