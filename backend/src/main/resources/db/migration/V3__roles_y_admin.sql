-- Rol de cada usuario. Los que ya existen quedan como CLIENTE
ALTER TABLE usuario
    ADD COLUMN rol ENUM('CLIENTE', 'ADMIN') NOT NULL DEFAULT 'CLIENTE';

-- Cuenta de administrador de ejemplo (datos ficticios).
-- La clave va sin encriptar igual que las demás, hasta que se agregue BCrypt
INSERT INTO usuario (nombre, correo, clave, fecha_registro, rol)
VALUES ('Administrador', 'admin@ejemplo.cl', 'admin123', NOW(6), 'ADMIN');
