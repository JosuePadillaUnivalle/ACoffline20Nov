package com.example.acusuario_rol.ui.splash;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.appcompat.app.AppCompatActivity;

import com.example.acusuario_rol.R;
import com.example.acusuario_rol.databinding.ActivitySplashBinding;
import com.example.acusuario_rol.ui.main.MainActivity;

/**
 * Activity de splash screen con animación
 */
public class SplashScreenActivity extends AppCompatActivity {
    
    private ActivitySplashBinding binding;
    private static final int SPLASH_DURATION = 2000; // 2 segundos
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        // Ocultar la barra de estado
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
        );
        
        // Animación de escala y opacidad del logo
        animateLogo();
    }
    
    private void animateLogo() {
        // Inicialmente invisible y pequeño
        binding.logoImageView.setAlpha(0f);
        binding.logoImageView.setScaleX(0.5f);
        binding.logoImageView.setScaleY(0.5f);
        
        // Animación de opacidad
        ObjectAnimator fadeIn = ObjectAnimator.ofFloat(binding.logoImageView, "alpha", 0f, 1f);
        fadeIn.setDuration(1000);
        fadeIn.setInterpolator(new DecelerateInterpolator());
        
        // Animación de escala
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(binding.logoImageView, "scaleX", 0.5f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(binding.logoImageView, "scaleY", 0.5f, 1f);
        scaleX.setDuration(1000);
        scaleY.setDuration(1000);
        scaleX.setInterpolator(new DecelerateInterpolator());
        scaleY.setInterpolator(new DecelerateInterpolator());
        
        // Iniciar animaciones
        fadeIn.start();
        scaleX.start();
        scaleY.start();
        
        // Después de la animación, esperar y navegar
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            navigateToMain();
        }, SPLASH_DURATION);
    }
    
    private void navigateToMain() {
        Intent intent = new Intent(SplashScreenActivity.this, MainActivity.class);
        startActivity(intent);
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        finish();
    }
}

