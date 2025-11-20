package com.example.acusuario_rol.utils;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.view.View;
import android.widget.TextView;

import com.example.acusuario_rol.R;
import com.google.android.material.snackbar.Snackbar;

/**
 * Helper para mostrar y actualizar el estado de conexión en la UI
 */
public class ConnectionStatusHelper {
    
    private Context context;
    private TextView statusIndicator;
    private BroadcastReceiver networkReceiver;
    private View rootView; // Para mostrar Snackbar
    
    public ConnectionStatusHelper(Context context, TextView statusIndicator, View rootView) {
        this.context = context;
        this.statusIndicator = statusIndicator;
        this.rootView = rootView;
        updateConnectionStatus();
        registerNetworkReceiver();
    }
    
    /**
     * Actualiza el indicador visual de conexión
     */
    public void updateConnectionStatus() {
        if (statusIndicator == null) return;
        
        boolean isOnline = NetworkUtils.isNetworkAvailable(context);
        
        if (isOnline) {
            statusIndicator.setText("● Online");
            statusIndicator.setTextColor(0xFF4CAF50); // Verde
            statusIndicator.setContentDescription("Conectado a internet");
        } else {
            statusIndicator.setText("● Offline");
            statusIndicator.setTextColor(0xFFFF5252); // Rojo
            statusIndicator.setContentDescription("Sin conexión a internet");
        }
    }
    
    /**
     * Registra un BroadcastReceiver para detectar cambios de red
     */
    private void registerNetworkReceiver() {
        networkReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                boolean isOnline = NetworkUtils.isNetworkAvailable(context);
                updateConnectionStatus();
                
                // Mostrar notificación cuando cambia el estado
                if (rootView != null) {
                    String message = isOnline 
                        ? context.getString(R.string.connection_restored)
                        : context.getString(R.string.connection_lost);
                    
                    Snackbar snackbar = Snackbar.make(rootView, message, Snackbar.LENGTH_SHORT);
                    snackbar.setBackgroundTint(isOnline ? 0xFF4CAF50 : 0xFFFF5252);
                    snackbar.setTextColor(0xFFFFFFFF);
                    snackbar.show();
                }
            }
        };
        
        IntentFilter filter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
        context.registerReceiver(networkReceiver, filter);
    }
    
    /**
     * Desregistra el BroadcastReceiver
     */
    public void unregister() {
        if (networkReceiver != null && context != null) {
            try {
                context.unregisterReceiver(networkReceiver);
            } catch (Exception e) {
                // Ignorar si ya está desregistrado
            }
        }
    }
    
    /**
     * Obtiene el estado actual de conexión
     */
    public boolean isOnline() {
        return NetworkUtils.isNetworkAvailable(context);
    }
}

