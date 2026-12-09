DROP DATABASE IF EXISTS iron_muscle;
CREATE DATABASE iron_muscle CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE iron_muscle;

CREATE TABLE tipo_plan (
                           id_tipo INT NOT NULL,
                           descripcion VARCHAR(35) NOT NULL,
                           CONSTRAINT pk_tipo_plan PRIMARY KEY (id_tipo),
                           CONSTRAINT uq_tipo_plan_descripcion UNIQUE (descripcion)
);

CREATE TABLE socio (
                       rut VARCHAR(12) NOT NULL,
                       nombre_completo VARCHAR(80) NOT NULL,
                       telefono VARCHAR(9) NOT NULL,
                       CONSTRAINT pk_socio PRIMARY KEY (rut)
);

CREATE TABLE plan_contratado (
                                 id INT NOT NULL AUTO_INCREMENT,
                                 id_tipo INT NOT NULL,
                                 rut_socio VARCHAR(12) NOT NULL,
                                 codigo_contrato VARCHAR(8) NOT NULL,
                                 duracion_meses INT NOT NULL,
                                 estado VARCHAR(25) NOT NULL,
                                 horario_acceso VARCHAR(15) NULL,
                                 evaluacion_nutri BOOLEAN NULL,
                                 disciplina VARCHAR(20) NULL,
                                 clases_semana INT NULL,
                                 sesiones_mes INT NULL,
                                 objetivo VARCHAR(25) NULL,
                                 valor_mensual DECIMAL(10, 2) NOT NULL,
                                 CONSTRAINT pk_plan_contratado PRIMARY KEY (id),
                                 CONSTRAINT uq_plan_codigo UNIQUE (codigo_contrato),
                                 CONSTRAINT fk_plan_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_plan (id_tipo),
                                 CONSTRAINT fk_plan_socio FOREIGN KEY (rut_socio) REFERENCES socio (rut)
);

INSERT INTO tipo_plan (id_tipo, descripcion) VALUES (1, 'Sala Libre');
INSERT INTO tipo_plan (id_tipo, descripcion) VALUES (2, 'Clases Grupales');
INSERT INTO tipo_plan (id_tipo, descripcion) VALUES (3, 'Entrenamiento Personalizado');