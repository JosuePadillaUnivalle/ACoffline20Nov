package com.example.acusuario_rol.ui.userlist;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.acusuario_rol.R;
import com.example.acusuario_rol.databinding.ItemUserBinding;
import com.example.acusuario_rol.domain.model.User;

import java.util.List;

/**
 * Adapter para el RecyclerView de usuarios
 */
public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {
    
    private List<User> userList;
    
    public UserAdapter(List<User> userList) {
        this.userList = userList;
    }
    
    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemUserBinding binding = ItemUserBinding.inflate(
            LayoutInflater.from(parent.getContext()),
            parent,
            false
        );
        return new UserViewHolder(binding);
    }
    
    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        if (userList == null || position < 0 || position >= userList.size()) {
            android.util.Log.e("UserAdapter", "onBindViewHolder - Posición inválida: " + position + ", lista size: " + (userList != null ? userList.size() : 0));
            return;
        }
        
        User user = userList.get(position);
        android.util.Log.d("UserAdapter", "onBindViewHolder - Posición: " + position + ", Usuario: " + user.getNombre());
        holder.bind(user);
        
        // Animación de entrada
        holder.itemView.setAnimation(
            AnimationUtils.loadAnimation(holder.itemView.getContext(), R.anim.item_animation)
        );
    }
    
    @Override
    public int getItemCount() {
        int count = userList != null ? userList.size() : 0;
        android.util.Log.d("UserAdapter", "getItemCount: " + count);
        return count;
    }
    
    /**
     * Actualiza la lista de usuarios y notifica al adapter
     */
    public void updateList(List<User> newUserList) {
        android.util.Log.d("UserAdapter", "updateList - Nueva lista tiene " + (newUserList != null ? newUserList.size() : 0) + " usuarios");
        this.userList = newUserList != null ? newUserList : new java.util.ArrayList<>();
        notifyDataSetChanged();
        android.util.Log.d("UserAdapter", "updateList - notifyDataSetChanged() llamado");
    }
    
    static class UserViewHolder extends RecyclerView.ViewHolder {
        private ItemUserBinding binding;
        
        public UserViewHolder(ItemUserBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
        
        public void bind(User user) {
            String nombre = user != null ? user.getNombre() : "";
            android.util.Log.d("UserAdapter", "bind - Estableciendo datos para usuario: " + nombre);
            
            if (binding.textViewUserName != null) {
                binding.textViewUserName.setText(nombre);
            }
            if (binding.textViewUserEmail != null) {
                binding.textViewUserEmail.setText(user != null ? user.getEmail() : "");
            }
            if (binding.textViewUserPhone != null) {
                binding.textViewUserPhone.setText(user != null ? user.getTelefono() : "");
            }
            
            if (user != null && user.getRolNombre() != null && !user.getRolNombre().isEmpty()) {
                if (binding.chipRole != null) {
                    binding.chipRole.setText(user.getRolNombre());
                    binding.chipRole.setVisibility(View.VISIBLE);
                }
            } else {
                if (binding.chipRole != null) {
                    binding.chipRole.setVisibility(View.GONE);
                }
            }
        }
    }
}

