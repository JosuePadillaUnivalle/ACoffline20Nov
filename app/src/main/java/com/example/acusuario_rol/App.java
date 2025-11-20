package com.example.acusuario_rol;

import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;

import com.example.acusuario_rol.data.db.AppDatabase;
import com.example.acusuario_rol.data.repository.UserRepository;
import com.example.acusuario_rol.utils.NetworkUtils;

/**
 * Clase Application para inicializar componentes globales
 */
public class App extends Application {
    
    private static App instance;
    private UserRepository userRepository;
    private boolean wasOffline = false;
    private BroadcastReceiver networkReceiver;
    
    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        
        // Inicializar base de datos
        AppDatabase.getInstance(this);
        
        // Inicializar repositorio
        userRepository = new UserRepository(this);
        
        // Inicializar estado de red
        wasOffline = !NetworkUtils.isNetworkAvailable(this);
        
        // Registrar receiver para cambios de conectividad
        registerNetworkReceiver();
    }
    
    private void registerNetworkReceiver() {
        networkReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                boolean isOnline = NetworkUtils.isNetworkAvailable(context);
                
                android.util.Log.d("App", "Cambio de red detectado - Online: " + isOnline);
                
                // Si estaba offline y ahora está online, sincronizar
                if (wasOffline && isOnline) {
                    android.util.Log.d("App", "Conexión restaurada - Sincronizando usuarios pendientes");
                    syncPendingUsers();
                }
                
                wasOffline = !isOnline;
            }
        };
        
        IntentFilter filter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
        registerReceiver(networkReceiver, filter);
    }
    
    private void syncPendingUsers() {
        if (userRepository != null) {
            userRepository.syncPendingUsers(new UserRepository.RepositoryCallback<Integer>() {
                @Override
                public void onSuccess(Integer count) {
                    // Usuarios sincronizados
                }
                
                @Override
                public void onError(String error) {
                    // Error en sincronización
                }
                
                @Override
                public android.content.Context getContext() {
                    return App.this;
                }
            });
        }
    }
    
    @Override
    public void onTerminate() {
        super.onTerminate();
        if (networkReceiver != null) {
            unregisterReceiver(networkReceiver);
        }
    }
    
    public static App getInstance() {
        return instance;
    }
}

