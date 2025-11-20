package com.example.acusuario_rol.ui.rolelist;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.acusuario_rol.R;
import com.example.acusuario_rol.data.repository.RoleRepository;
import com.example.acusuario_rol.databinding.ActivityRoleListBinding;
import com.example.acusuario_rol.domain.model.Role;
import com.example.acusuario_rol.ui.roleform.RoleFormActivity;
import com.example.acusuario_rol.utils.ConnectionStatusHelper;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity para mostrar la lista de roles en un RecyclerView
 */
public class RoleListActivity extends AppCompatActivity {
    
    private ActivityRoleListBinding binding;
    private RoleAdapter roleAdapter;
    private RoleRepository roleRepository;
    private List<Role> roleList;
    private ConnectionStatusHelper connectionStatusHelper;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRoleListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        setupToolbar();
        setupRecyclerView();
        setupFab();
        setupSwipeRefresh();
        setupConnectionStatus();
        
        roleRepository = new RoleRepository(this);
        roleList = new ArrayList<>();
        
        loadRoles();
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
            getSupportActionBar().setTitle("Roles");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            binding.toolbar.setNavigationOnClickListener(v -> finish());
        }
    }
    
    private void setupRecyclerView() {
        roleAdapter = new RoleAdapter(roleList, new RoleAdapter.OnRoleClickListener() {
            @Override
            public void onRoleClick(Role role) {
                // Mostrar opciones: Editar o Eliminar
                showRoleOptions(role);
            }
        });
        binding.recyclerViewRoles.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewRoles.setAdapter(roleAdapter);
    }
    
    private void setupFab() {
        binding.fabAddRole.setOnClickListener(v -> {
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
                    
                    Intent intent = new Intent(RoleListActivity.this, RoleFormActivity.class);
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_up, R.anim.fade_out);
                })
                .start();
        });
    }
    
    private void setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener(() -> {
            loadRoles();
        });
        
        // Colores del indicador de refresh
        binding.swipeRefreshLayout.setColorSchemeResources(
            R.color.colorPrimary,
            R.color.colorSecondary
        );
    }
    
    private void showRoleOptions(Role role) {
        String[] options = {"Editar", "Eliminar"};
        
        new AlertDialog.Builder(this)
            .setTitle(role.getNombre())
            .setItems(options, (dialog, which) -> {
                if (which == 0) {
                    // Editar
                    Intent intent = new Intent(RoleListActivity.this, RoleFormActivity.class);
                    intent.putExtra("role", role);
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_up, R.anim.fade_out);
                } else if (which == 1) {
                    // Eliminar
                    confirmDeleteRole(role);
                }
            })
            .show();
    }
    
    private void confirmDeleteRole(Role role) {
        new AlertDialog.Builder(this)
            .setTitle("Eliminar Rol")
            .setMessage("¿Está seguro de eliminar el rol \"" + role.getNombre() + "\"?")
            .setPositiveButton("Eliminar", (dialog, which) -> deleteRole(role))
            .setNegativeButton("Cancelar", null)
            .show();
    }
    
    private void deleteRole(Role role) {
        binding.progressBar.setVisibility(View.VISIBLE);
        
        roleRepository.deleteRole(role.getIdRol(), new RoleRepository.RepositoryCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean success) {
                binding.progressBar.setVisibility(View.GONE);
                Snackbar.make(binding.getRoot(), "Rol eliminado exitosamente", Snackbar.LENGTH_SHORT).show();
                loadRoles();
            }
            
            @Override
            public void onError(String error) {
                binding.progressBar.setVisibility(View.GONE);
                Snackbar.make(binding.getRoot(), "Error: " + error, Snackbar.LENGTH_LONG).show();
            }
            
            @Override
            public android.content.Context getContext() {
                return RoleListActivity.this;
            }
        });
    }
    
    private void loadRoles() {
        Log.d("RoleListActivity", "loadRoles - Iniciando carga de roles");
        
        // Verificar estado de conexión
        boolean isOnline = com.example.acusuario_rol.utils.NetworkUtils.isNetworkAvailable(this);
        String mode = isOnline ? "ONLINE" : "OFFLINE";
        Log.d("RoleListActivity", "Modo actual: " + mode);
        
        // No mostrar progressBar si es un refresh (ya está el indicador de SwipeRefresh)
        if (!binding.swipeRefreshLayout.isRefreshing()) {
            binding.progressBar.setVisibility(View.VISIBLE);
        }
        
        roleRepository.getRoles(new RoleRepository.RepositoryCallback<List<Role>>() {
            @Override
            public void onSuccess(List<Role> roles) {
                Log.d("RoleListActivity", "onSuccess - Roles recibidos: " + roles.size());
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefreshLayout.setRefreshing(false);
                
                roleList.clear();
                roleList.addAll(roles);
                Log.d("RoleListActivity", "roleList actualizada con " + roleList.size() + " roles");
                
                // Usar el método updateList del adapter en lugar de solo notifyDataSetChanged
                roleAdapter.updateList(new ArrayList<>(roleList));
                
                // Verificar visibilidad del RecyclerView
                if (roles.isEmpty()) {
                    binding.textViewEmpty.setVisibility(View.VISIBLE);
                    binding.recyclerViewRoles.setVisibility(View.GONE);
                    Log.d("RoleListActivity", "Lista vacía - Ocultando RecyclerView, mostrando textViewEmpty");
                    Snackbar.make(binding.getRoot(), 
                        "No hay roles disponibles.\n\n" +
                        "Verifica:\n" +
                        "1. Que la API REST esté funcionando\n" +
                        "2. Que haya datos en SQL Server\n" +
                        "3. Revisa Logcat para más detalles", 
                        Snackbar.LENGTH_LONG).show();
                } else {
                    binding.textViewEmpty.setVisibility(View.GONE);
                    binding.recyclerViewRoles.setVisibility(View.VISIBLE);
                    Log.d("RoleListActivity", "Roles mostrados en pantalla: " + roles.size());
                    Log.d("RoleListActivity", "RecyclerView visibility: " + (binding.recyclerViewRoles.getVisibility() == View.VISIBLE ? "VISIBLE" : "GONE"));
                    Log.d("RoleListActivity", "RecyclerView adapter item count: " + roleAdapter.getItemCount());
                    
                    // Mostrar mensaje informativo según el modo
                    boolean isOnlineNow = com.example.acusuario_rol.utils.NetworkUtils.isNetworkAvailable(RoleListActivity.this);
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
                Log.e("RoleListActivity", "onError: " + error);
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefreshLayout.setRefreshing(false);
                // Mostrar error detallado
                Snackbar.make(binding.getRoot(), error, Snackbar.LENGTH_INDEFINITE)
                    .setAction("Cerrar", v -> {})
                    .show();
                binding.textViewEmpty.setVisibility(View.VISIBLE);
                binding.recyclerViewRoles.setVisibility(View.GONE);
            }
            
            @Override
            public android.content.Context getContext() {
                return RoleListActivity.this;
            }
        });
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Recargar datos cuando vuelve a la actividad
        loadRoles();
    }
}

