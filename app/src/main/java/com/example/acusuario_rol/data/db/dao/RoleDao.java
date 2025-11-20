package com.example.acusuario_rol.data.db.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.acusuario_rol.data.db.entity.RoleEntity;

import java.util.List;

/**
 * DAO para operaciones de base de datos relacionadas con Roles
 */
@Dao
public interface RoleDao {
    
    @Query("SELECT * FROM roles ORDER BY nombre ASC")
    List<RoleEntity> getAllRoles();
    
    @Query("SELECT * FROM roles WHERE idRol = :idRol")
    RoleEntity getRoleById(int idRol);
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertRole(RoleEntity role);
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAllRoles(List<RoleEntity> roles);
    
    @Update
    void updateRole(RoleEntity role);
    
    @Delete
    void deleteRole(RoleEntity role);
    
    @Query("DELETE FROM roles")
    void deleteAllRoles();
}

