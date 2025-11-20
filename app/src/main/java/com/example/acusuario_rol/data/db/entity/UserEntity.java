package com.example.acusuario_rol.data.db.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;

/**
 * Entidad Room para representar un Usuario en la base de datos local
 */
@Entity(
    tableName = "usuarios",
    foreignKeys = @ForeignKey(
        entity = RoleEntity.class,
        parentColumns = "idRol",
        childColumns = "idRol",
        onDelete = ForeignKey.CASCADE
    )
)
public class UserEntity {
    @PrimaryKey
    private int idUsuario;
    
    private String nombre;
    
    private String email;
    
    private String telefono;
    
    private int idRol;
    
    private boolean pendienteSync;
    
    public UserEntity() {
        this.pendienteSync = false;
    }
    
    public UserEntity(int idUsuario, String nombre, String email, String telefono, int idRol, boolean pendienteSync) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.idRol = idRol;
        this.pendienteSync = pendienteSync;
    }
    
    public int getIdUsuario() {
        return idUsuario;
    }
    
    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getTelefono() {
        return telefono;
    }
    
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
    
    public int getIdRol() {
        return idRol;
    }
    
    public void setIdRol(int idRol) {
        this.idRol = idRol;
    }
    
    public boolean isPendienteSync() {
        return pendienteSync;
    }
    
    public void setPendienteSync(boolean pendienteSync) {
        this.pendienteSync = pendienteSync;
    }
}

