package com.example.acusuario_rol.data.api.dto;

import com.google.gson.annotations.SerializedName;

/**
 * DTO para representar un Rol desde la API REST
 */
public class RoleDto {
    @SerializedName("IdRol")
    private int idRol;
    
    @SerializedName("Nombre")
    private String nombre;
    
    public RoleDto() {
    }
    
    public RoleDto(int idRol, String nombre) {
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

