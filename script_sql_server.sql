-- Script SQL para crear las tablas en SQL Server
-- Base de datos: api_movil (o la que uses en Somee)

USE api_movil;
GO

-- Tabla Roles
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[roles]') AND type in (N'U'))
BEGIN
    CREATE TABLE [dbo].[roles] (
        [idRol] INT IDENTITY(1,1) PRIMARY KEY,
        [nombre] NVARCHAR(100) NOT NULL
    );
    PRINT 'Tabla roles creada exitosamente';
END
ELSE
BEGIN
    PRINT 'La tabla roles ya existe';
END
GO

-- Tabla Usuarios
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[usuarios]') AND type in (N'U'))
BEGIN
    CREATE TABLE [dbo].[usuarios] (
        [idUsuario] INT IDENTITY(1,1) PRIMARY KEY,
        [nombre] NVARCHAR(100) NOT NULL,
        [email] NVARCHAR(100) NOT NULL,
        [telefono] NVARCHAR(20) NOT NULL,
        [idRol] INT NOT NULL,
        CONSTRAINT [FK_usuarios_roles] FOREIGN KEY ([idRol]) 
            REFERENCES [dbo].[roles]([idRol]) 
            ON DELETE CASCADE
    );
    PRINT 'Tabla usuarios creada exitosamente';
END
ELSE
BEGIN
    PRINT 'La tabla usuarios ya existe';
END
GO

-- Índices para mejorar el rendimiento
IF NOT EXISTS (SELECT * FROM sys.indexes WHERE name = 'IX_usuarios_idRol' AND object_id = OBJECT_ID('usuarios'))
BEGIN
    CREATE INDEX IX_usuarios_idRol ON [dbo].[usuarios]([idRol]);
    PRINT 'Índice IX_usuarios_idRol creado';
END
GO

IF NOT EXISTS (SELECT * FROM sys.indexes WHERE name = 'IX_usuarios_email' AND object_id = OBJECT_ID('usuarios'))
BEGIN
    CREATE INDEX IX_usuarios_email ON [dbo].[usuarios]([email]);
    PRINT 'Índice IX_usuarios_email creado';
END
GO

-- Datos de ejemplo (opcional)
-- INSERT INTO [dbo].[roles] ([nombre]) VALUES ('Administrador');
-- INSERT INTO [dbo].[roles] ([nombre]) VALUES ('Usuario');
-- INSERT INTO [dbo].[roles] ([nombre]) VALUES ('Invitado');
GO

PRINT 'Script ejecutado correctamente';

