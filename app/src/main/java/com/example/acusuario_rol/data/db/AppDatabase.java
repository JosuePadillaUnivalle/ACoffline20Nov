package com.example.acusuario_rol.data.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.acusuario_rol.data.db.dao.RoleDao;
import com.example.acusuario_rol.data.db.dao.UserDao;
import com.example.acusuario_rol.data.db.entity.RoleEntity;
import com.example.acusuario_rol.data.db.entity.UserEntity;

/**
 * Base de datos Room (SQLite LOCAL) para almacenamiento offline.
 * IMPORTANTE: Esta es una base de datos SQLite LOCAL en el dispositivo.
 * La app NUNCA se conecta directamente a SQL Server.
 * Flujo: Android → API REST (Somee) → SQL Server (Somee)
 */
@Database(
    entities = {RoleEntity.class, UserEntity.class},
    version = 1,
    exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {
    
    private static final String DATABASE_NAME = "app_database";
    private static AppDatabase instance;
    
    public abstract RoleDao roleDao();
    public abstract UserDao userDao();
    
    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                context.getApplicationContext(),
                AppDatabase.class,
                DATABASE_NAME
            )
            .fallbackToDestructiveMigration()
            .build();
        }
        return instance;
    }
}

