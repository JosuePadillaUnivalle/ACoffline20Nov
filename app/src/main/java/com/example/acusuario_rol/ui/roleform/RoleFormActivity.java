package com.example.acusuario_rol.ui.roleform;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.acusuario_rol.R;
import com.example.acusuario_rol.data.repository.RoleRepository;
import com.example.acusuario_rol.databinding.ActivityRoleFormBinding;
import com.example.acusuario_rol.domain.model.Role;
import com.google.android.material.snackbar.Snackbar;

/**
 * Activity para crear o editar un rol
 */
public class RoleFormActivity extends AppCompatActivity {
    
    private ActivityRoleFormBinding binding;
    private RoleRepository roleRepository;
    private Role roleToEdit;
    private boolean isEditMode = false;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRoleFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        roleRepository = new RoleRepository(this);
        
        // Verificar si es modo edición
        roleToEdit = (Role) getIntent().getSerializableExtra("role");
        if (roleToEdit != null) {
            isEditMode = true;
        }
        
        setupToolbar();
        setupSaveButton();
        
        if (isEditMode) {
            loadRoleData();
        }
    }
    
    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(isEditMode ? "Editar Rol" : "Nuevo Rol");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            binding.toolbar.setNavigationOnClickListener(v -> finish());
        }
    }
    
    private void loadRoleData() {
        if (roleToEdit != null) {
            binding.textInputNombre.getEditText().setText(roleToEdit.getNombre());
        }
    }
    
    private void setupSaveButton() {
        binding.buttonSave.setOnClickListener(v -> {
            if (validateForm()) {
                saveRole();
            }
        });
    }
    
    private boolean validateForm() {
        String nombre = binding.textInputNombre.getEditText().getText().toString().trim();
        
        if (TextUtils.isEmpty(nombre)) {
            binding.textInputNombre.setError("El nombre es requerido");
            return false;
        } else {
            binding.textInputNombre.setError(null);
        }
        
        return true;
    }
    
    private void saveRole() {
        String nombre = binding.textInputNombre.getEditText().getText().toString().trim();
        
        Role role = new Role();
        role.setNombre(nombre);
        
        if (isEditMode && roleToEdit != null) {
            role.setIdRol(roleToEdit.getIdRol());
        }
        
        binding.buttonSave.setEnabled(false);
        binding.progressBar.setVisibility(View.VISIBLE);
        
        if (isEditMode) {
            roleRepository.updateRole(role, new RoleRepository.RepositoryCallback<Role>() {
                @Override
                public void onSuccess(Role updatedRole) {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.buttonSave.setEnabled(true);
                    Toast.makeText(RoleFormActivity.this, "Rol guardado exitosamente", Toast.LENGTH_SHORT).show();
                    finish();
                    overridePendingTransition(R.anim.slide_down, R.anim.fade_out);
                }
                
                @Override
                public void onError(String error) {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.buttonSave.setEnabled(true);
                    Snackbar.make(binding.getRoot(), "Error: " + error, Snackbar.LENGTH_LONG).show();
                }
                
                @Override
                public android.content.Context getContext() {
                    return RoleFormActivity.this;
                }
            });
        } else {
            roleRepository.createRole(role, new RoleRepository.RepositoryCallback<Role>() {
                @Override
                public void onSuccess(Role createdRole) {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.buttonSave.setEnabled(true);
                    Toast.makeText(RoleFormActivity.this, "Rol guardado exitosamente", Toast.LENGTH_SHORT).show();
                    finish();
                    overridePendingTransition(R.anim.slide_down, R.anim.fade_out);
                }
                
                @Override
                public void onError(String error) {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.buttonSave.setEnabled(true);
                    Snackbar.make(binding.getRoot(), "Error: " + error, Snackbar.LENGTH_LONG).show();
                }
                
                @Override
                public android.content.Context getContext() {
                    return RoleFormActivity.this;
                }
            });
        }
    }
}

