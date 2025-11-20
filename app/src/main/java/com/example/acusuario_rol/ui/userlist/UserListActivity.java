package com.example.acusuario_rol.ui.userlist;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.acusuario_rol.R;
import com.example.acusuario_rol.data.repository.RoleRepository;
import com.example.acusuario_rol.data.repository.UserRepository;
import com.example.acusuario_rol.databinding.ActivityUserListBinding;
import com.example.acusuario_rol.domain.model.Role;
import com.example.acusuario_rol.domain.model.User;
import com.example.acusuario_rol.ui.userform.UserFormActivity;
import com.example.acusuario_rol.utils.ConnectionStatusHelper;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity para mostrar la lista de usuarios en un RecyclerView
 */
public class UserListActivity extends AppCompatActivity {
    
    private ActivityUserListBinding binding;
    private UserAdapter userAdapter;
    private UserRepository userRepository;
    private RoleRepository roleRepository;
    private List<User> userList;
    private ConnectionStatusHelper connectionStatusHelper;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUserListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        setupToolbar();
        setupRecyclerView();
        setupFab();
        setupConnectionStatus();
        
        userRepository = new UserRepository(this);
        roleRepository = new RoleRepository(this);
        userList = new ArrayList<>();
        
        loadInitialData();
    }
    
    private void setupConnectionStatus() {
        connectionStatusHelper = new ConnectionStatusHelper(
            this,
            binding.textViewConnectionStatus,
            binding.getRoot()
        );
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (connectionStatusHelper != null) {
            connectionStatusHelper.unregister();
        }
    }
    
    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Usuarios");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            binding.toolbar.setNavigationOnClickListener(v -> finish());
        }
    }
    
    private void setupRecyclerView() {
        userAdapter = new UserAdapter(userList);
        binding.recyclerViewUsers.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewUsers.setAdapter(userAdapter);
    }
    
    private void setupFab() {
        binding.fabAddUser.setOnClickListener(v -> {
            // Animación de escala al presionar
            v.animate()
                .scaleX(0.9f)
                .scaleY(0.9f)
                .setDuration(100)
                .withEndAction(() -> {
                    v.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(100)
                        .start();
                    
                    Intent intent = new Intent(UserListActivity.this, UserFormActivity.class);
                    startActivityForResult(intent, 1);
                    overridePendingTransition(R.anim.slide_up, R.anim.fade_out);
                })
                .start();
        });
    }
    
    private void loadInitialData() {
        binding.progressBar.setVisibility(View.VISIBLE);
        
        // Cargar roles primero (necesarios para mostrar nombres)
        roleRepository.getRoles(new RoleRepository.RepositoryCallback<List<Role>>() {
            @Override
            public void onSuccess(List<Role> roles) {
                // Luego cargar usuarios
                loadUsers();
            }
            
            @Override
            public void onError(String error) {
                // Continuar aunque falle la carga de roles
                loadUsers();
            }
            
            @Override
            public android.content.Context getContext() {
                return UserListActivity.this;
            }
        });
    }
    
    private void loadUsers() {
        // Verificar estado de conexión
        boolean isOnline = com.example.acusuario_rol.utils.NetworkUtils.isNetworkAvailable(this);
        String mode = isOnline ? "ONLINE" : "OFFLINE";
        android.util.Log.d("UserListActivity", "Modo actual: " + mode);
        
        userRepository.getUsers(new UserRepository.RepositoryCallback<List<User>>() {
            @Override
            public void onSuccess(List<User> users) {
                android.util.Log.d("UserListActivity", "onSuccess - Usuarios recibidos: " + users.size());
                binding.progressBar.setVisibility(View.GONE);
                
                userList.clear();
                userList.addAll(users);
                android.util.Log.d("UserListActivity", "userList actualizada con " + userList.size() + " usuarios");
                
                // Usar el método updateList del adapter
                userAdapter.updateList(new java.util.ArrayList<>(userList));
                
                if (users.isEmpty()) {
                    binding.textViewEmpty.setVisibility(View.VISIBLE);
                    binding.recyclerViewUsers.setVisibility(View.GONE);
                    android.util.Log.d("UserListActivity", "Lista vacía - Ocultando RecyclerView, mostrando textViewEmpty");
                } else {
                    binding.textViewEmpty.setVisibility(View.GONE);
                    binding.recyclerViewUsers.setVisibility(View.VISIBLE);
                    android.util.Log.d("UserListActivity", "Usuarios mostrados en pantalla: " + users.size());
                    android.util.Log.d("UserListActivity", "RecyclerView visibility: " + (binding.recyclerViewUsers.getVisibility() == View.VISIBLE ? "VISIBLE" : "GONE"));
                    android.util.Log.d("UserListActivity", "RecyclerView adapter item count: " + userAdapter.getItemCount());
                    
                    // Mostrar mensaje informativo según el modo
                    boolean isOnlineNow = com.example.acusuario_rol.utils.NetworkUtils.isNetworkAvailable(UserListActivity.this);
                    if (!isOnlineNow) {
                        Snackbar.make(binding.getRoot(), 
                            "Modo OFFLINE: Mostrando datos guardados localmente.\n" +
                            "Activa internet para sincronizar con el servidor.", 
                            Snackbar.LENGTH_SHORT).show();
                    } else {
                        Snackbar.make(binding.getRoot(), 
                            "Modo ONLINE: Datos sincronizados desde el servidor.", 
                            Snackbar.LENGTH_SHORT).show();
                    }
                }
            }
            
            @Override
            public void onError(String error) {
                binding.progressBar.setVisibility(View.GONE);
                Snackbar.make(binding.getRoot(), error, Snackbar.LENGTH_LONG).show();
                binding.textViewEmpty.setVisibility(View.VISIBLE);
                binding.recyclerViewUsers.setVisibility(View.GONE);
            }
            
            @Override
            public android.content.Context getContext() {
                return UserListActivity.this;
            }
        });
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Recargar datos cuando vuelve a la actividad
        loadUsers();
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, android.content.Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        // Recargar usuarios después de crear uno nuevo
        if (resultCode == RESULT_OK) {
            loadUsers();
        }
    }
}

