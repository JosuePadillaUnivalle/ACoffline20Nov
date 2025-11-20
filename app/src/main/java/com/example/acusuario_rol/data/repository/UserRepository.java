package com.example.acusuario_rol.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.acusuario_rol.data.api.ApiClient;
import com.example.acusuario_rol.data.api.ApiService;
import com.example.acusuario_rol.data.api.dto.UserDto;
import com.example.acusuario_rol.data.db.AppDatabase;
import com.example.acusuario_rol.data.db.dao.RoleDao;
import com.example.acusuario_rol.data.db.dao.UserDao;
import com.example.acusuario_rol.data.db.entity.RoleEntity;
import com.example.acusuario_rol.data.db.entity.UserEntity;
import com.example.acusuario_rol.data.mapper.UserMapper;
import com.example.acusuario_rol.domain.model.User;
import com.example.acusuario_rol.utils.NetworkUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repositorio para manejar la lógica de datos de Usuarios.
 * Online: Consume API REST (Somee) y guarda en Room (SQLite local).
 * Offline: Lee desde Room (SQLite local).
 * IMPORTANTE: Solo se conecta a la API REST, nunca directamente a SQL Server.
 */
public class UserRepository {
    
    private ApiService apiService;
    private UserDao userDao;
    private RoleDao roleDao;
    private ExecutorService executor;
    private Handler mainHandler;
    
    public UserRepository(Context context) {
        apiService = ApiClient.getInstance().getApiService();
        AppDatabase db = AppDatabase.getInstance(context);
        userDao = db.userDao();
        roleDao = db.roleDao();
        executor = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }
    
    /**
     * Obtiene la lista de usuarios (desde API si hay internet, desde Room si no)
     */
    public void getUsers(RepositoryCallback<List<User>> callback) {
        boolean hasNetwork = NetworkUtils.isNetworkAvailable(callback.getContext());
        android.util.Log.d("UserRepository", "getUsers - Tiene internet: " + hasNetwork);
        
        if (hasNetwork) {
            // Modo online: obtener de API (fuente de verdad)
            android.util.Log.d("UserRepository", "MODO ONLINE - Intentando obtener usuarios de API: http://demomoviljosue.somee.com/api/usuarios");
            apiService.getUsuarios().enqueue(new Callback<List<UserDto>>() {
                @Override
                public void onResponse(Call<List<UserDto>> call, retrofit2.Response<List<UserDto>> response) {
                    android.util.Log.d("UserRepository", "Respuesta de API - Código: " + response.code() + ", Exitoso: " + response.isSuccessful());
                    
                    executor.execute(() -> {
                        if (response.isSuccessful() && response.body() != null) {
                            List<UserDto> userDtos = response.body();
                            android.util.Log.d("UserRepository", "API EXITOSA - Usuarios recibidos de API: " + userDtos.size());
                            
                            // Si la respuesta está vacía, usar usuarios locales como fallback
                            if (userDtos.isEmpty()) {
                                android.util.Log.w("UserRepository", "La API devolvió una lista vacía - Usando usuarios locales como fallback");
                                getUsersFromLocal(callback);
                                return;
                            }
                            
                            // PASO 1: Limpiar BD local antes de insertar usuarios de la API
                            android.util.Log.d("UserRepository", "Limpiando BD local (deleteAllUsers)");
                            userDao.deleteAllUsers();
                            android.util.Log.d("UserRepository", "BD local limpiada");
                            
                            // PASO 2: Convertir DTOs a Entities y guardar en Room
                            List<UserEntity> apiEntities = UserMapper.dtoListToEntityList(userDtos);
                            android.util.Log.d("UserRepository", "Entidades creadas desde DTOs: " + apiEntities.size());
                            userDao.insertAllUsers(apiEntities);
                            android.util.Log.d("UserRepository", "Usuarios de API guardados en Room: " + apiEntities.size());
                            
                            // PASO 3: Enriquecer con nombres de roles y devolver
                            List<User> users = enrichUsersWithRoleNames(apiEntities);
                            android.util.Log.d("UserRepository", "API COMO FUENTE DE VERDAD - Total usuarios a mostrar: " + users.size());
                            mainHandler.post(() -> callback.onSuccess(users));
                        } else {
                            // API falló: usar usuarios locales como fallback
                            android.util.Log.e("UserRepository", "API FALLÓ - Código: " + response.code() + " - Usando usuarios locales como fallback");
                            getUsersFromLocal(callback);
                        }
                    });
                }
                
                @Override
                public void onFailure(Call<List<UserDto>> call, Throwable t) {
                    // Si falla la conexión, usar usuarios locales como fallback
                    android.util.Log.e("UserRepository", "ERROR DE CONEXIÓN - Usando usuarios locales como fallback", t);
                    getUsersFromLocal(callback);
                }
            });
        } else {
            // Modo offline: obtener desde Room
            android.util.Log.d("UserRepository", "MODO OFFLINE - Obteniendo usuarios desde BD local");
            getUsersFromLocal(callback);
        }
    }
    
    private void getUsersFromLocal(RepositoryCallback<List<User>> callback) {
        executor.execute(() -> {
            List<UserEntity> entities = userDao.getAllUsers();
            List<User> users = enrichUsersWithRoleNames(entities);
            mainHandler.post(() -> {
                if (users.isEmpty()) {
                    callback.onError("No hay usuarios disponibles");
                } else {
                    callback.onSuccess(users);
                }
            });
        });
    }
    
    /**
     * Crea un nuevo usuario
     */
    public void createUser(User user, RepositoryCallback<User> callback) {
        if (NetworkUtils.isNetworkAvailable(callback.getContext())) {
            // Modo online: enviar a API
            UserDto userDto = UserMapper.modelToDto(user);
            apiService.createUsuario(userDto).enqueue(new Callback<UserDto>() {
                @Override
                public void onResponse(Call<UserDto> call, Response<UserDto> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        UserDto createdDto = response.body();
                        // Guardar en Room
                        executor.execute(() -> {
                            UserEntity entity = UserMapper.dtoToEntity(createdDto, false);
                            userDao.insertUser(entity);
                            User createdUser = UserMapper.entityToModel(entity);
                            mainHandler.post(() -> callback.onSuccess(createdUser));
                        });
                    } else {
                        callback.onError("Error al crear usuario en el servidor");
                    }
                }
                
                @Override
                public void onFailure(Call<UserDto> call, Throwable t) {
                    callback.onError("Error de conexión: " + t.getMessage());
                }
            });
        } else {
            // Modo offline: guardar en Room con pendienteSync = true
            executor.execute(() -> {
                // Generar un ID temporal negativo para usuarios pendientes
                UserEntity entity = new UserEntity(
                    -1, // ID temporal
                    user.getNombre(),
                    user.getEmail(),
                    user.getTelefono(),
                    user.getIdRol(),
                    true // pendienteSync
                );
                userDao.insertUser(entity);
                User savedUser = UserMapper.entityToModel(entity);
                mainHandler.post(() -> callback.onSuccess(savedUser));
            });
        }
    }
    
    /**
     * Sincroniza usuarios pendientes cuando vuelve internet
     */
    public void syncPendingUsers(RepositoryCallback<Integer> callback) {
        executor.execute(() -> {
            List<UserEntity> pendingUsers = userDao.getPendingSyncUsers();
            if (pendingUsers.isEmpty()) {
                mainHandler.post(() -> callback.onSuccess(0));
                return;
            }
            
            final int[] syncedCount = {0};
            final int totalCount = pendingUsers.size();
            
            for (UserEntity entity : pendingUsers) {
                UserDto userDto = UserMapper.entityToDto(entity);
                apiService.createUsuario(userDto).enqueue(new Callback<UserDto>() {
                    @Override
                    public void onResponse(Call<UserDto> call, Response<UserDto> response) {
                        if (response.isSuccessful()) {
                            executor.execute(() -> {
                                entity.setPendienteSync(false);
                                if (response.body() != null) {
                                    entity.setIdUsuario(response.body().getIdUsuario());
                                }
                                userDao.updateUser(entity);
                                syncedCount[0]++;
                                if (syncedCount[0] == totalCount) {
                                    mainHandler.post(() -> callback.onSuccess(syncedCount[0]));
                                }
                            });
                        } else {
                            syncedCount[0]++;
                            if (syncedCount[0] == totalCount) {
                                mainHandler.post(() -> callback.onSuccess(syncedCount[0]));
                            }
                        }
                    }
                    
                    @Override
                    public void onFailure(Call<UserDto> call, Throwable t) {
                        syncedCount[0]++;
                        if (syncedCount[0] == totalCount) {
                            mainHandler.post(() -> callback.onSuccess(syncedCount[0]));
                        }
                    }
                });
            }
        });
    }
    
    /**
     * Enriquece la lista de usuarios con los nombres de sus roles
     */
    private List<User> enrichUsersWithRoleNames(List<UserEntity> entities) {
        android.util.Log.d("UserRepository", "enrichUsersWithRoleNames - Procesando " + entities.size() + " entidades");
        List<User> users = UserMapper.entityListToModelList(entities);
        Map<Integer, String> roleNamesMap = new HashMap<>();
        
        List<RoleEntity> roles = roleDao.getAllRoles();
        android.util.Log.d("UserRepository", "enrichUsersWithRoleNames - Roles encontrados en BD local: " + roles.size());
        for (RoleEntity role : roles) {
            roleNamesMap.put(role.getIdRol(), role.getNombre());
            android.util.Log.d("UserRepository", "enrichUsersWithRoleNames - Rol mapeado: idRol=" + role.getIdRol() + ", nombre=" + role.getNombre());
        }
        
        for (User user : users) {
            String roleName = roleNamesMap.get(user.getIdRol());
            if (roleName != null) {
                user.setRolNombre(roleName);
                android.util.Log.d("UserRepository", "enrichUsersWithRoleNames - Usuario " + user.getNombre() + " tiene rol: " + roleName);
            } else {
                android.util.Log.w("UserRepository", "enrichUsersWithRoleNames - Usuario " + user.getNombre() + " tiene idRol=" + user.getIdRol() + " pero no se encontró el rol en BD local");
            }
        }
        
        android.util.Log.d("UserRepository", "enrichUsersWithRoleNames - Retornando " + users.size() + " usuarios enriquecidos");
        return users;
    }
    
    public interface RepositoryCallback<T> {
        void onSuccess(T data);
        void onError(String error);
        Context getContext();
    }
}

