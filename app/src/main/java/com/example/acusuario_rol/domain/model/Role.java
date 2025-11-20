package com.example.acusuario_rol.domain.model;

import java.io.Serializable;

/**
 * Modelo de dominio para Rol
 */
public class Role implements Serializable {
    private int idRol;
    private String nombre;
    
    public Role() {
    }
    
    public Role(int idRol, String nombre) {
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

