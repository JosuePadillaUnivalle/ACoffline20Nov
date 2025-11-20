package com.example.acusuario_rol.ui.rolelist;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.acusuario_rol.R;
import com.example.acusuario_rol.databinding.ItemRoleBinding;
import com.example.acusuario_rol.domain.model.Role;

import java.util.List;

/**
 * Adapter para el RecyclerView de roles
 */
public class RoleAdapter extends RecyclerView.Adapter<RoleAdapter.RoleViewHolder> {
    
    private List<Role> roleList;
    private OnRoleClickListener listener;
    
    public interface OnRoleClickListener {
        void onRoleClick(Role role);
    }
    
    public RoleAdapter(List<Role> roleList, OnRoleClickListener listener) {
        this.roleList = roleList;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public RoleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRoleBinding binding = ItemRoleBinding.inflate(
            LayoutInflater.from(parent.getContext()),
            parent,
            false
        );
        return new RoleViewHolder(binding);
    }
    
    @Override
    public void onBindViewHolder(@NonNull RoleViewHolder holder, int position) {
        if (roleList == null || position < 0 || position >= roleList.size()) {
            android.util.Log.e("RoleAdapter", "onBindViewHolder - Posición inválida: " + position + ", lista size: " + (roleList != null ? roleList.size() : 0));
            return;
        }
        
        Role role = roleList.get(position);
        android.util.Log.d("RoleAdapter", "onBindViewHolder - Posición: " + position + ", Rol: " + role.getNombre());
        holder.bind(role);
        
        // Animación de entrada
        holder.itemView.setAnimation(
            AnimationUtils.loadAnimation(holder.itemView.getContext(), R.anim.item_animation)
        );
        
        // Click listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRoleClick(role);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        int count = roleList != null ? roleList.size() : 0;
        android.util.Log.d("RoleAdapter", "getItemCount: " + count);
        return count;
    }
    
    /**
     * Actualiza la lista de roles y notifica al adapter
     */
    public void updateList(List<Role> newRoleList) {
        android.util.Log.d("RoleAdapter", "updateList - Nueva lista tiene " + (newRoleList != null ? newRoleList.size() : 0) + " roles");
        this.roleList = newRoleList != null ? newRoleList : new java.util.ArrayList<>();
        notifyDataSetChanged();
        android.util.Log.d("RoleAdapter", "updateList - notifyDataSetChanged() llamado");
    }
    
    static class RoleViewHolder extends RecyclerView.ViewHolder {
        private ItemRoleBinding binding;
        
        public RoleViewHolder(ItemRoleBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
        
        public void bind(Role role) {
            String nombre = role != null ? role.getNombre() : "";
            android.util.Log.d("RoleAdapter", "bind - Estableciendo texto: " + nombre);
            
            if (binding == null) {
                android.util.Log.e("RoleAdapter", "bind - binding es NULL!");
                return;
            }
            
            if (binding.textViewRoleName != null) {
                // Establecer texto directamente
                binding.textViewRoleName.setText(nombre != null ? nombre : "");
                
                // Forzar color negro usando el recurso del sistema
                binding.textViewRoleName.setTextColor(
                    android.graphics.Color.parseColor("#000000")
                );
                
                // Asegurar visibilidad
                binding.textViewRoleName.setVisibility(View.VISIBLE);
                binding.textViewRoleName.setAlpha(1.0f);
                
                // Forzar invalidación del view
                binding.textViewRoleName.invalidate();
                binding.textViewRoleName.requestLayout();
                
                android.util.Log.d("RoleAdapter", "bind - TextView configurado: texto='" + 
                    binding.textViewRoleName.getText() + 
                    "', color=" + binding.textViewRoleName.getCurrentTextColor() +
                    ", visibility=" + binding.textViewRoleName.getVisibility() +
                    ", width=" + binding.textViewRoleName.getWidth() +
                    ", height=" + binding.textViewRoleName.getHeight());
            } else {
                android.util.Log.e("RoleAdapter", "bind - textViewRoleName es NULL!");
            }
        }
    }
}

