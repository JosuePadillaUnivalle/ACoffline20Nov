package com.example.acusuario_rol.ui.userform;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.acusuario_rol.R;
import com.example.acusuario_rol.data.repository.RoleRepository;
import com.example.acusuario_rol.data.repository.UserRepository;
import com.example.acusuario_rol.databinding.ActivityUserFormBinding;
import com.example.acusuario_rol.domain.model.Role;
import com.example.acusuario_rol.domain.model.User;
import com.example.acusuario_rol.utils.NetworkUtils;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity para crear un nuevo usuario mediante formulario
 */
public class UserFormActivity extends AppCompatActivity {
    
    private ActivityUserFormBinding binding;
    private UserRepository userRepository;
    private RoleRepository roleRepository;
    private List<Role> roleList;
    private int selectedRoleId = -1;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUserFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        setupToolbar();
        setupSpinner();
        setupSaveButton();
        
        userRepository = new UserRepository(this);
        roleRepository = new RoleRepository(this);
        roleList = new ArrayList<>();
        
        loadRoles();
    }
    
    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Nuevo Usuario");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            binding.toolbar.setNavigationOnClickListener(v -> finish());
        }
    }
    
    private void setupSpinner() {
        binding.spinnerRole.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0 && position <= roleList.size()) {
                    selectedRoleId = roleList.get(position - 1).getIdRol();
                } else {
                    selectedRoleId = -1;
                }
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedRoleId = -1;
            }
        });
    }
    
    private void setupSaveButton() {
        binding.buttonSave.setOnClickListener(v -> {
            if (validateForm()) {
                saveUser();
            }
        });
    }
    
    private void loadRoles() {
        binding.progressBar.setVisibility(View.VISIBLE);
        android.util.Log.d("UserFormActivity", "loadRoles - Iniciando carga de roles");
        
        roleRepository.getRoles(new RoleRepository.RepositoryCallback<List<Role>>() {
            @Override
            public void onSuccess(List<Role> roles) {
                android.util.Log.d("UserFormActivity", "onSuccess - Roles recibidos: " + roles.size());
                binding.progressBar.setVisibility(View.GONE);
                roleList.clear();
                roleList.addAll(roles);
                android.util.Log.d("UserFormActivity", "roleList actualizada con " + roleList.size() + " roles");
                populateSpinner();
            }
            
            @Override
            public void onError(String error) {
                android.util.Log.e("UserFormActivity", "onError - Error al cargar roles: " + error);
                binding.progressBar.setVisibility(View.GONE);
                Snackbar.make(binding.getRoot(), "Error al cargar roles: " + error, Snackbar.LENGTH_LONG).show();
                // Aún así, intentar mostrar el spinner vacío para que el usuario vea que algo pasó
                populateSpinner();
            }
            
            @Override
            public android.content.Context getContext() {
                return UserFormActivity.this;
            }
        });
    }
    
    private void populateSpinner() {
        android.util.Log.d("UserFormActivity", "populateSpinner - roleList tiene " + roleList.size() + " roles");
        
        List<String> roleNames = new ArrayList<>();
        roleNames.add("Seleccione un rol");
        
        for (Role role : roleList) {
            String nombre = role.getNombre();
            android.util.Log.d("UserFormActivity", "Agregando rol al spinner: " + nombre + " (idRol: " + role.getIdRol() + ")");
            roleNames.add(nombre);
        }
        
        android.util.Log.d("UserFormActivity", "Total items en spinner: " + roleNames.size());
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_item,
            roleNames
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerRole.setAdapter(adapter);
        adapter.notifyDataSetChanged();
        android.util.Log.d("UserFormActivity", "Spinner actualizado con adapter");
    }
    
    private boolean validateForm() {
        boolean isValid = true;
        
        String nombre = binding.textInputNombre.getEditText().getText().toString().trim();
        String email = binding.textInputEmail.getEditText().getText().toString().trim();
        String telefono = binding.textInputTelefono.getEditText().getText().toString().trim();
        
        if (TextUtils.isEmpty(nombre)) {
            binding.textInputNombre.setError("El nombre es requerido");
            isValid = false;
        } else {
            binding.textInputNombre.setError(null);
        }
        
        if (TextUtils.isEmpty(email)) {
            binding.textInputEmail.setError("El email es requerido");
            isValid = false;
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.textInputEmail.setError("Email inválido");
            isValid = false;
        } else {
            binding.textInputEmail.setError(null);
        }
        
        if (TextUtils.isEmpty(telefono)) {
            binding.textInputTelefono.setError("El teléfono es requerido");
            isValid = false;
        } else {
            binding.textInputTelefono.setError(null);
        }
        
        if (selectedRoleId == -1) {
            Toast.makeText(this, "Por favor seleccione un rol", Toast.LENGTH_SHORT).show();
            isValid = false;
        }
        
        return isValid;
    }
    
    private void saveUser() {
        String nombre = binding.textInputNombre.getEditText().getText().toString().trim();
        String email = binding.textInputEmail.getEditText().getText().toString().trim();
        String telefono = binding.textInputTelefono.getEditText().getText().toString().trim();
        
        User user = new User();
        user.setNombre(nombre);
        user.setEmail(email);
        user.setTelefono(telefono);
        user.setIdRol(selectedRoleId);
        
        binding.buttonSave.setEnabled(false);
        binding.progressBar.setVisibility(View.VISIBLE);
        
        userRepository.createUser(user, new UserRepository.RepositoryCallback<User>() {
            @Override
            public void onSuccess(User createdUser) {
                binding.progressBar.setVisibility(View.GONE);
                binding.buttonSave.setEnabled(true);
                
                if (NetworkUtils.isNetworkAvailable(UserFormActivity.this)) {
                    Toast.makeText(UserFormActivity.this, "Usuario creado exitosamente", Toast.LENGTH_SHORT).show();
                } else {
                    Snackbar.make(
                        binding.getRoot(),
                        "Usuario guardado localmente. Se sincronizará cuando haya conexión.",
                        Snackbar.LENGTH_LONG
                    ).show();
                }
                
                // Volver a la lista después de un breve delay
                binding.getRoot().postDelayed(() -> {
                    // Establecer resultado para que UserListActivity recargue
                    setResult(RESULT_OK);
                    finish();
                    overridePendingTransition(R.anim.slide_down, R.anim.fade_out);
                }, 1000);
            }
            
            @Override
            public void onError(String error) {
                binding.progressBar.setVisibility(View.GONE);
                binding.buttonSave.setEnabled(true);
                Snackbar.make(binding.getRoot(), "Error: " + error, Snackbar.LENGTH_LONG).show();
            }
            
            @Override
            public android.content.Context getContext() {
                return UserFormActivity.this;
            }
        });
    }
}

