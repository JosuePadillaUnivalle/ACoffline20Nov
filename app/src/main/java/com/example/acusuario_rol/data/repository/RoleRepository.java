package com.example.acusuario_rol.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.example.acusuario_rol.data.api.ApiClient;
import com.example.acusuario_rol.data.api.ApiService;
import com.example.acusuario_rol.data.api.dto.RoleDto;
import com.example.acusuario_rol.data.db.AppDatabase;
import com.example.acusuario_rol.data.db.dao.RoleDao;
import com.example.acusuario_rol.data.db.entity.RoleEntity;
import com.example.acusuario_rol.data.mapper.RoleMapper;
import com.example.acusuario_rol.domain.model.Role;
import com.example.acusuario_rol.utils.NetworkUtils;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repositorio para manejar la lógica de datos de Roles.
 * Online: Consume API REST (Somee) y guarda en Room (SQLite local).
 * Offline: Lee desde Room (SQLite local).
 * IMPORTANTE: Solo se conecta a la API REST, nunca directamente a SQL Server.
 */
public class RoleRepository {
    
    private ApiService apiService;
    private RoleDao roleDao;
    private ExecutorService executor;
    private Handler mainHandler;
    
    public RoleRepository(Context context) {
        apiService = ApiClient.getInstance().getApiService();
        roleDao = AppDatabase.getInstance(context).roleDao();
        executor = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }
    
    /**
     * Obtiene la lista de roles (desde API si hay internet, desde Room si no)
     * Si hay internet y la API responde exitosamente: limpia BD local y usa solo roles de la API
     * Solo si no hay internet o hay error: usa roles locales como fallback
     */
    public void getRoles(RepositoryCallback<List<Role>> callback) {
        boolean hasNetwork = NetworkUtils.isNetworkAvailable(callback.getContext());
        Log.d("RoleRepository", "getRoles - Tiene internet: " + hasNetwork);
        
        if (hasNetwork) {
            // Modo online: obtener de API (fuente de verdad)
            Log.d("RoleRepository", "MODO ONLINE - Intentando obtener roles de API: http://demomoviljosue.somee.com/api/roles");
            apiService.getRoles().enqueue(new Callback<List<RoleDto>>() {
                @Override
                public void onResponse(Call<List<RoleDto>> call, Response<List<RoleDto>> response) {
                    Log.d("RoleRepository", "Respuesta de API - Código: " + response.code() + ", Exitoso: " + response.isSuccessful());
                    Log.d("RoleRepository", "Response body es null: " + (response.body() == null));
                    
                    executor.execute(() -> {
                        if (response.isSuccessful() && response.body() != null) {
                            // API respondió exitosamente: usar API como fuente de verdad
                            List<RoleDto> roleDtos = response.body();
                            Log.d("RoleRepository", "API EXITOSA - Roles recibidos de API: " + roleDtos.size());
                            
                            // Log detallado de cada DTO recibido
                            for (RoleDto dto : roleDtos) {
                                Log.d("RoleRepository", "DTO recibido - idRol: " + dto.getIdRol() + ", nombre: " + dto.getNombre());
                            }
                            
                            // Si la respuesta está vacía, usar roles locales como fallback
                            if (roleDtos.isEmpty()) {
                                Log.w("RoleRepository", "La API devolvió una lista vacía - Usando roles locales como fallback");
                                List<RoleEntity> localEntities = roleDao.getAllRoles();
                                List<Role> roles = RoleMapper.entityListToModelList(localEntities);
                                mainHandler.post(() -> {
                                    if (roles.isEmpty()) {
                                        callback.onError("La API no devolvió roles. Verifica que el endpoint GET api/roles esté funcionando y que haya datos en SQL Server.");
                                    } else {
                                        Log.d("RoleRepository", "FALLBACK LOCAL - Mostrando " + roles.size() + " roles locales (API vacía)");
                                        callback.onSuccess(roles);
                                    }
                                });
                                return;
                            }
                            
                            // PASO 1: Limpiar BD local antes de insertar roles de la API
                            Log.d("RoleRepository", "Limpiando BD local (deleteAllRoles)");
                            roleDao.deleteAllRoles();
                            Log.d("RoleRepository", "BD local limpiada");
                            
                            // PASO 2: Convertir DTOs a Entities y guardar en Room
                            List<RoleEntity> apiEntities = RoleMapper.dtoListToEntityList(roleDtos);
                            Log.d("RoleRepository", "Entidades creadas desde DTOs: " + apiEntities.size());
                            for (RoleEntity entity : apiEntities) {
                                Log.d("RoleRepository", "Entity creada - idRol: " + entity.getIdRol() + ", nombre: " + entity.getNombre());
                            }
                            
                            roleDao.insertAllRoles(apiEntities);
                            Log.d("RoleRepository", "Roles de API guardados en Room: " + apiEntities.size());
                            
                            // PASO 3: Devolver solo los roles de la API (sin mezclar con locales)
                            List<Role> roles = RoleMapper.entityListToModelList(apiEntities);
                            Log.d("RoleRepository", "API COMO FUENTE DE VERDAD - Total roles a mostrar: " + roles.size());
                            for (Role role : roles) {
                                Log.d("RoleRepository", "Role final - idRol: " + role.getIdRol() + ", nombre: " + role.getNombre());
                            }
                            mainHandler.post(() -> {
                                Log.d("RoleRepository", "Llamando callback.onSuccess desde hilo principal con " + roles.size() + " roles de la API");
                                callback.onSuccess(roles);
                            });
                        } else {
                            // API falló: usar roles locales como fallback
                            Log.e("RoleRepository", "API FALLÓ - Código: " + response.code() + " - Usando roles locales como fallback");
                            String errorMsg = "Error al obtener roles de la API";
                            if (response.code() == 404) {
                                errorMsg = "El endpoint GET api/roles no existe (404).\n\n" +
                                    "Verifica que:\n" +
                                    "1. La API REST esté configurada en Somee\n" +
                                    "2. El endpoint GET api/roles esté implementado\n" +
                                    "3. La URL sea: http://demomoviljosue.somee.com/api/roles";
                            } else if (response.code() == 500) {
                                errorMsg = "Error del servidor (500). Verifica que la API esté funcionando correctamente.";
                            } else if (response.code() != 0) {
                                errorMsg += " (Código HTTP: " + response.code() + ")";
                            }
                            
                            // Intentar leer el mensaje de error del servidor
                            try {
                                if (response.errorBody() != null) {
                                    String errorBody = response.errorBody().string();
                                    Log.e("RoleRepository", "Error body: " + errorBody);
                                    if (errorBody != null && !errorBody.isEmpty()) {
                                        errorMsg += "\n\nDetalles: " + errorBody;
                                    }
                                }
                            } catch (Exception e) {
                                Log.e("RoleRepository", "Error al leer errorBody", e);
                            }
                            
                            // FALLBACK: Leer roles locales
                            List<RoleEntity> localEntities = roleDao.getAllRoles();
                            List<Role> roles = RoleMapper.entityListToModelList(localEntities);
                            Log.d("RoleRepository", "FALLBACK LOCAL - Usando " + roles.size() + " roles locales (API falló)");
                            final String finalErrorMsg = errorMsg;
                            mainHandler.post(() -> {
                                if (roles.isEmpty()) {
                                    callback.onError(finalErrorMsg);
                                } else {
                                    // Devolver roles locales como fallback
                                    callback.onSuccess(roles);
                                }
                            });
                        }
                    });
                }
                
                @Override
                public void onFailure(Call<List<RoleDto>> call, Throwable t) {
                    // Si falla la conexión, usar roles locales como fallback
                    Log.e("RoleRepository", "ERROR DE CONEXIÓN - Usando roles locales como fallback", t);
                    final String errorMsg = "Error de conexión con la API: " + (t.getMessage() != null ? t.getMessage() : "Error desconocido") +
                        "\n\nURL intentada: http://demomoviljosue.somee.com/api/roles" +
                        "\n\nVerifica que:\n" +
                        "1. El dispositivo tenga internet\n" +
                        "2. La API REST esté funcionando\n" +
                        "3. La URL sea accesible desde el dispositivo";
                    
                    // FALLBACK: Leer roles locales
                    executor.execute(() -> {
                        List<RoleEntity> localEntities = roleDao.getAllRoles();
                        List<Role> roles = RoleMapper.entityListToModelList(localEntities);
                        Log.d("RoleRepository", "FALLBACK LOCAL - Usando " + roles.size() + " roles locales (error de conexión)");
                        mainHandler.post(() -> {
                            if (roles.isEmpty()) {
                                callback.onError(errorMsg);
                            } else {
                                // Devolver roles locales como fallback
                                callback.onSuccess(roles);
                            }
                        });
                    });
                }
            });
        } else {
            // Modo offline: obtener desde Room
            Log.d("RoleRepository", "MODO OFFLINE - Obteniendo roles desde BD local");
            getRolesFromLocal(callback);
        }
    }
    
    private void getRolesFromLocal(RepositoryCallback<List<Role>> callback) {
        executor.execute(() -> {
            List<RoleEntity> entities = roleDao.getAllRoles();
            List<Role> roles = RoleMapper.entityListToModelList(entities);
            Log.d("RoleRepository", "MODO OFFLINE - Roles encontrados en BD local: " + roles.size());
            for (Role role : roles) {
                Log.d("RoleRepository", "Role local - idRol: " + role.getIdRol() + ", nombre: " + role.getNombre());
            }
            mainHandler.post(() -> {
                if (roles.isEmpty()) {
                    callback.onError("No hay roles disponibles en la base de datos local.\n\n" +
                        "Los roles se cargan desde la API REST cuando hay internet.\n" +
                        "Verifica que la API esté funcionando y que haya datos en SQL Server.");
                } else {
                    Log.d("RoleRepository", "MODO OFFLINE - Devolviendo " + roles.size() + " roles locales");
                    callback.onSuccess(roles);
                }
            });
        });
    }
    
    /**
     * Crea un nuevo rol
     */
    public void createRole(Role role, RepositoryCallback<Role> callback) {
        if (NetworkUtils.isNetworkAvailable(callback.getContext())) {
            // Crear DTO sin idRol (el servidor lo asignará)
            RoleDto roleDto = new RoleDto();
            roleDto.setNombre(role.getNombre());
            
            apiService.createRole(roleDto).enqueue(new Callback<RoleDto>() {
                @Override
                public void onResponse(Call<RoleDto> call, Response<RoleDto> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        RoleDto createdDto = response.body();
                        executor.execute(() -> {
                            RoleEntity entity = RoleMapper.dtoToEntity(createdDto);
                            roleDao.insertRole(entity);
                            Role createdRole = RoleMapper.entityToModel(entity);
                            mainHandler.post(() -> callback.onSuccess(createdRole));
                        });
                    } else {
                        // Si el endpoint no existe (404), guardar localmente
                        if (response.code() == 404) {
                            // El servidor no tiene el endpoint, guardar solo localmente
                            executor.execute(() -> {
                                // Generar un ID temporal negativo para roles locales
                                int tempId = (int) System.currentTimeMillis() % Integer.MAX_VALUE;
                                if (tempId > 0) tempId = -tempId;
                                
                                RoleEntity entity = new RoleEntity(tempId, role.getNombre());
                                roleDao.insertRole(entity);
                                Role createdRole = RoleMapper.entityToModel(entity);
                                mainHandler.post(() -> {
                                    callback.onSuccess(createdRole);
                                });
                            });
                        } else {
                            // Otro error del servidor
                            String errorMsg = "Error al crear rol en el servidor";
                            if (response.code() != 0) {
                                errorMsg += " (Código: " + response.code() + ")";
                            }
                            try {
                                if (response.errorBody() != null) {
                                    String errorBody = response.errorBody().string();
                                    if (errorBody != null && !errorBody.isEmpty()) {
                                        errorMsg += ": " + errorBody;
                                    }
                                }
                            } catch (Exception e) {
                                // Ignorar error al leer el body
                            }
                            callback.onError(errorMsg);
                        }
                    }
                }
                
                @Override
                public void onFailure(Call<RoleDto> call, Throwable t) {
                    // Si falla la conexión, guardar localmente
                    executor.execute(() -> {
                        int tempId = (int) System.currentTimeMillis() % Integer.MAX_VALUE;
                        if (tempId > 0) tempId = -tempId;
                        
                        RoleEntity entity = new RoleEntity(tempId, role.getNombre());
                        roleDao.insertRole(entity);
                        Role createdRole = RoleMapper.entityToModel(entity);
                        mainHandler.post(() -> callback.onSuccess(createdRole));
                    });
                }
            });
        } else {
            // Sin internet, guardar localmente
            executor.execute(() -> {
                int tempId = (int) System.currentTimeMillis() % Integer.MAX_VALUE;
                if (tempId > 0) tempId = -tempId;
                
                RoleEntity entity = new RoleEntity(tempId, role.getNombre());
                roleDao.insertRole(entity);
                Role createdRole = RoleMapper.entityToModel(entity);
                mainHandler.post(() -> callback.onSuccess(createdRole));
            });
        }
    }
    
    /**
     * Actualiza un rol existente
     */
    public void updateRole(Role role, RepositoryCallback<Role> callback) {
        if (NetworkUtils.isNetworkAvailable(callback.getContext())) {
            RoleDto roleDto = new RoleDto(role.getIdRol(), role.getNombre());
            apiService.updateRole(role.getIdRol(), roleDto).enqueue(new Callback<RoleDto>() {
                @Override
                public void onResponse(Call<RoleDto> call, Response<RoleDto> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        RoleDto updatedDto = response.body();
                        executor.execute(() -> {
                            RoleEntity entity = RoleMapper.dtoToEntity(updatedDto);
                            roleDao.updateRole(entity);
                            Role updatedRole = RoleMapper.entityToModel(entity);
                            mainHandler.post(() -> callback.onSuccess(updatedRole));
                        });
                    } else {
                        // Si el endpoint no existe (404), actualizar solo localmente
                        if (response.code() == 404) {
                            executor.execute(() -> {
                                RoleEntity entity = roleDao.getRoleById(role.getIdRol());
                                if (entity != null) {
                                    entity.setNombre(role.getNombre());
                                    roleDao.updateRole(entity);
                                    Role updatedRole = RoleMapper.entityToModel(entity);
                                    mainHandler.post(() -> callback.onSuccess(updatedRole));
                                } else {
                                    mainHandler.post(() -> callback.onError("Rol no encontrado localmente"));
                                }
                            });
                        } else {
                            String errorMsg = "Error al actualizar rol en el servidor";
                            if (response.code() != 0) {
                                errorMsg += " (Código: " + response.code() + ")";
                            }
                            try {
                                if (response.errorBody() != null) {
                                    String errorBody = response.errorBody().string();
                                    if (errorBody != null && !errorBody.isEmpty()) {
                                        errorMsg += ": " + errorBody;
                                    }
                                }
                            } catch (Exception e) {
                                // Ignorar error al leer el body
                            }
                            callback.onError(errorMsg);
                        }
                    }
                }
                
                @Override
                public void onFailure(Call<RoleDto> call, Throwable t) {
                    // Si falla, actualizar localmente
                    executor.execute(() -> {
                        RoleEntity entity = roleDao.getRoleById(role.getIdRol());
                        if (entity != null) {
                            entity.setNombre(role.getNombre());
                            roleDao.updateRole(entity);
                            Role updatedRole = RoleMapper.entityToModel(entity);
                            mainHandler.post(() -> callback.onSuccess(updatedRole));
                        } else {
                            mainHandler.post(() -> callback.onError("Rol no encontrado"));
                        }
                    });
                }
            });
        } else {
            // Sin internet, actualizar localmente
            executor.execute(() -> {
                RoleEntity entity = roleDao.getRoleById(role.getIdRol());
                if (entity != null) {
                    entity.setNombre(role.getNombre());
                    roleDao.updateRole(entity);
                    Role updatedRole = RoleMapper.entityToModel(entity);
                    mainHandler.post(() -> callback.onSuccess(updatedRole));
                } else {
                    mainHandler.post(() -> callback.onError("Rol no encontrado"));
                }
            });
        }
    }
    
    /**
     * Elimina un rol
     */
    public void deleteRole(int idRol, RepositoryCallback<Boolean> callback) {
        if (NetworkUtils.isNetworkAvailable(callback.getContext())) {
            apiService.deleteRole(idRol).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        executor.execute(() -> {
                            RoleEntity entity = roleDao.getRoleById(idRol);
                            if (entity != null) {
                                roleDao.deleteRole(entity);
                            }
                            mainHandler.post(() -> callback.onSuccess(true));
                        });
                    } else {
                        // Si el endpoint no existe (404), eliminar solo localmente
                        if (response.code() == 404) {
                            executor.execute(() -> {
                                RoleEntity entity = roleDao.getRoleById(idRol);
                                if (entity != null) {
                                    roleDao.deleteRole(entity);
                                }
                                mainHandler.post(() -> callback.onSuccess(true));
                            });
                        } else {
                            String errorMsg = "Error al eliminar rol en el servidor";
                            if (response.code() != 0) {
                                errorMsg += " (Código: " + response.code() + ")";
                            }
                            try {
                                if (response.errorBody() != null) {
                                    String errorBody = response.errorBody().string();
                                    if (errorBody != null && !errorBody.isEmpty()) {
                                        errorMsg += ": " + errorBody;
                                    }
                                }
                            } catch (Exception e) {
                                // Ignorar error al leer el body
                            }
                            callback.onError(errorMsg);
                        }
                    }
                }
                
                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    // Si falla, eliminar localmente
                    executor.execute(() -> {
                        RoleEntity entity = roleDao.getRoleById(idRol);
                        if (entity != null) {
                            roleDao.deleteRole(entity);
                        }
                        mainHandler.post(() -> callback.onSuccess(true));
                    });
                }
            });
        } else {
            // Sin internet, eliminar localmente
            executor.execute(() -> {
                RoleEntity entity = roleDao.getRoleById(idRol);
                if (entity != null) {
                    roleDao.deleteRole(entity);
                }
                mainHandler.post(() -> callback.onSuccess(true));
            });
        }
    }
    
    public interface RepositoryCallback<T> {
        void onSuccess(T data);
        void onError(String error);
        Context getContext();
    }
}

