package com.example.acusuario_rol.data.api.dto;

import com.google.gson.annotations.SerializedName;

/**
 * DTO para representar un Usuario desde/hacia la API REST
 */
public class UserDto {
    @SerializedName("IdUsuario")
    private int idUsuario;
    
    @SerializedName("Nombre")
    private String nombre;
    
    @SerializedName("Email")
    private String email;
    
    @SerializedName("Telefono")
    private String telefono;
    
    @SerializedName("IdRol")
    private int idRol;
    
    public UserDto() {
    }
    
    public UserDto(int idUsuario, String nombre, String email, String telefono, int idRol) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.idRol = idRol;
    }
    
    // Constructor para crear usuario (sin idUsuario)
    public UserDto(String nombre, String email, String telefono, int idRol) {
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.idRol = idRol;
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
}

