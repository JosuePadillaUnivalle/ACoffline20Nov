-- Script para insertar un rol de prueba en SQL Server
-- Ejecuta este script en SQL Server Management Studio o en el administrador de Somee

USE api_movil;
GO

-- Insertar un rol de prueba
INSERT INTO [dbo].[roles] ([nombre])
VALUES ('Administrador');
GO

-- Insertar otro rol de prueba
INSERT INTO [dbo].[roles] ([nombre])
VALUES ('Usuario');
GO

-- Insertar un tercer rol
INSERT INTO [dbo].[roles] ([nombre])
VALUES ('Invitado');
GO

-- Verificar que se insertaron correctamente
SELECT * FROM [dbo].[roles];
GO

PRINT 'Roles de prueba insertados correctamente';

