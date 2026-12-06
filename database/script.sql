CREATE DATABASE IF NOT EXISTS iron_muscle_db;
USE iron_muscle_db;

CREATE TABLE socio (
                       rut VARCHAR(12) PRIMARY KEY,
                       nombre_completo VARCHAR(100) NOT NULL,
                       telefono VARCHAR(9) NOT NULL
);

CREATE TABLE plan_contratado (
                                 codigo VARCHAR(10) PRIMARY KEY,
                                 rut_socio VARCHAR(12) NOT NULL,
                                 tipo_plan ENUM('SALA_LIBRE', 'CLASES_GRUPALES', 'PERSONALIZADO') NOT NULL,
                                 duracion_meses INT NOT NULL,
                                 estado ENUM('Pendiente de pago', 'Activo', 'Suspendido', 'Finalizado') NOT NULL,
    -- Atributos Sala Libre
                                 horario_acceso VARCHAR(20) NULL,
                                 evaluacion_nutricional BOOLEAN NULL,
    -- Atributos Clases Grupales
                                 disciplina VARCHAR(30) NULL,
                                 clases_semana INT NULL,
    -- Atributos Entrenamiento Personalizado
                                 sesiones_mes INT NULL,
                                 objetivo VARCHAR(30) NULL,
    -- Valor calculado
                                 valor_mensual DECIMAL(10, 2) NOT NULL,
                                 FOREIGN KEY (rut_socio) REFERENCES socio(rut)
);