package com.example.acusuario_rol.data.db.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.acusuario_rol.data.db.entity.UserEntity;

import java.util.List;

/**
 * DAO para operaciones de base de datos relacionadas con Usuarios
 */
@Dao
public interface UserDao {
    
    @Query("SELECT * FROM usuarios ORDER BY nombre ASC")
    List<UserEntity> getAllUsers();
    
    @Query("SELECT * FROM usuarios WHERE idUsuario = :idUsuario")
    UserEntity getUserById(int idUsuario);
    
    @Query("SELECT * FROM usuarios WHERE pendienteSync = 1")
    List<UserEntity> getPendingSyncUsers();
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUser(UserEntity user);
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAllUsers(List<UserEntity> users);
    
    @Update
    void updateUser(UserEntity user);
    
    @Delete
    void deleteUser(UserEntity user);
    
    @Query("DELETE FROM usuarios")
    void deleteAllUsers();
}

