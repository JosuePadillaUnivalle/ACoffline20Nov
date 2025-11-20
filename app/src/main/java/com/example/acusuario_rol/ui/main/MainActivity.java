package com.example.acusuario_rol.ui.main;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.appcompat.app.AppCompatActivity;

import com.example.acusuario_rol.R;
import com.example.acusuario_rol.data.repository.RoleRepository;
import com.example.acusuario_rol.data.repository.UserRepository;
import com.example.acusuario_rol.databinding.ActivityMainBinding;
import com.example.acusuario_rol.ui.rolelist.RoleListActivity;
import com.example.acusuario_rol.ui.userlist.UserListActivity;
import com.example.acusuario_rol.utils.ConnectionStatusHelper;

/**
 * Activity principal con cards para navegar a Usuarios y Roles
 */
public class MainActivity extends AppCompatActivity {
    
    private ActivityMainBinding binding;
    private UserRepository userRepository;
    private RoleRepository roleRepository;
    private ConnectionStatusHelper connectionStatusHelper;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        setupToolbar();
        setupCards();
        animateCards();
        setupConnectionStatus();
        
        // Inicializar repositorios y cargar datos iniciales
        userRepository = new UserRepository(this);
        roleRepository = new RoleRepository(this);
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
    
    private void loadInitialData() {
        // Cargar roles y usuarios al iniciar para poblar la BD local
        roleRepository.getRoles(new RoleRepository.RepositoryCallback<java.util.List<com.example.acusuario_rol.domain.model.Role>>() {
            @Override
            public void onSuccess(java.util.List<com.example.acusuario_rol.domain.model.Role> data) {
                // Roles cargados
            }
            
            @Override
            public void onError(String error) {
                // Error al cargar roles
            }
            
            @Override
            public android.content.Context getContext() {
                return MainActivity.this;
            }
        });
        
        userRepository.getUsers(new UserRepository.RepositoryCallback<java.util.List<com.example.acusuario_rol.domain.model.User>>() {
            @Override
            public void onSuccess(java.util.List<com.example.acusuario_rol.domain.model.User> data) {
                // Usuarios cargados
            }
            
            @Override
            public void onError(String error) {
                // Error al cargar usuarios
            }
            
            @Override
            public android.content.Context getContext() {
                return MainActivity.this;
            }
        });
    }
    
    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.app_name);
        }
    }
    
    private void setupCards() {
        // Card de Usuarios
        binding.cardUsuarios.setOnClickListener(v -> {
            animateCardClick(v, () -> {
                Intent intent = new Intent(MainActivity.this, UserListActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            });
        });
        
        // Card de Roles
        binding.cardRoles.setOnClickListener(v -> {
            animateCardClick(v, () -> {
                Intent intent = new Intent(MainActivity.this, RoleListActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            });
        });
    }
    
    private void animateCardClick(View view, Runnable onComplete) {
        ObjectAnimator scaleDownX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 0.95f);
        ObjectAnimator scaleDownY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 0.95f);
        ObjectAnimator scaleUpX = ObjectAnimator.ofFloat(view, "scaleX", 0.95f, 1f);
        ObjectAnimator scaleUpY = ObjectAnimator.ofFloat(view, "scaleY", 0.95f, 1f);
        
        scaleDownX.setDuration(100);
        scaleDownY.setDuration(100);
        scaleUpX.setDuration(100);
        scaleUpY.setDuration(100);
        
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.play(scaleDownX).with(scaleDownY);
        animatorSet.play(scaleUpX).with(scaleUpY).after(scaleDownX);
        animatorSet.start();
        
        view.postDelayed(onComplete, 150);
    }
    
    private void animateCards() {
        // Animar entrada de las cards desde abajo
        binding.cardUsuarios.setTranslationY(100f);
        binding.cardUsuarios.setAlpha(0f);
        binding.cardRoles.setTranslationY(100f);
        binding.cardRoles.setAlpha(0f);
        
        // Animación para card Usuarios
        ObjectAnimator translateY1 = ObjectAnimator.ofFloat(binding.cardUsuarios, "translationY", 100f, 0f);
        ObjectAnimator alpha1 = ObjectAnimator.ofFloat(binding.cardUsuarios, "alpha", 0f, 1f);
        translateY1.setDuration(500);
        alpha1.setDuration(500);
        translateY1.setInterpolator(new DecelerateInterpolator());
        
        // Animación para card Roles
        ObjectAnimator translateY2 = ObjectAnimator.ofFloat(binding.cardRoles, "translationY", 100f, 0f);
        ObjectAnimator alpha2 = ObjectAnimator.ofFloat(binding.cardRoles, "alpha", 0f, 1f);
        translateY2.setDuration(500);
        alpha2.setDuration(500);
        translateY2.setInterpolator(new DecelerateInterpolator());
        translateY2.setStartDelay(150);
        alpha2.setStartDelay(150);
        
        translateY1.start();
        alpha1.start();
        translateY2.start();
        alpha2.start();
    }
}

