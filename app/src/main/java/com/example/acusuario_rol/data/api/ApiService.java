package com.example.acusuario_rol.data.api;

import com.example.acusuario_rol.data.api.dto.RoleDto;
import com.example.acusuario_rol.data.api.dto.UserDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

/**
 * Interfaz Retrofit para consumir la API REST
 */
public interface ApiService {
    
    // Roles
    @GET("api/roles")
    Call<List<RoleDto>> getRoles();
    
    @POST("api/roles")
    Call<RoleDto> createRole(@Body RoleDto roleDto);
    
    @PUT("api/roles/{id}")
    Call<RoleDto> updateRole(@Path("id") int id, @Body RoleDto roleDto);
    
    @DELETE("api/roles/{id}")
    Call<Void> deleteRole(@Path("id") int id);
    
    // Usuarios
    @GET("api/usuarios")
    Call<List<UserDto>> getUsuarios();
    
    @POST("api/usuarios")
    Call<UserDto> createUsuario(@Body UserDto userDto);
}

