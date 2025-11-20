package com.example.acusuario_rol.data.db.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Entidad Room para representar un Rol en la base de datos local
 */
@Entity(tableName = "roles")
public class RoleEntity {
    @PrimaryKey
    private int idRol;
    
    private String nombre;
    
    public RoleEntity() {
    }
    
    public RoleEntity(int idRol, String nombre) {
        this.idRol = idRol;
        this.nombre = nombre;
    }
    
    public int getIdRol() {
        return idRol;
    }
    
    public void setIdRol(int idRol) {
        this.idRol = idRol;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}

