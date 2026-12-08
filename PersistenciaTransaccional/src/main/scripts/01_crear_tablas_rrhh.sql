USE recursos_humanos;

-- 1. Tabla PAISES 
    CREATE TABLE PAISES (
        pais_ID INT NOT NULL AUTO_INCREMENT,
        pais_nombre VARCHAR(60) NOT NULL,   
        CONSTRAINT pk_paises PRIMARY KEY (pais_ID)
    ) ENGINE=InnoDB;

-- 2. Tabla CARGOS 
CREATE TABLE CARGOS (
    cargo_ID INT NOT NULL AUTO_INCREMENT,
    cargo_nombre VARCHAR(60) NOT NULL,
    cargo_sueldo_minimo DECIMAL(12, 2) NOT NULL,
    cargo_sueldo_maximo DECIMAL(12, 2) NOT NULL,
    CONSTRAINT pk_cargos PRIMARY KEY (cargo_ID)
) ENGINE=InnoDB;

-- 3. Tabla CIUDADES 
CREATE TABLE CIUDADES (
    ciud_ID INT NOT NULL AUTO_INCREMENT,
    ciud_pais_ID INT NOT NULL,
    ciud_nombre VARCHAR(60) NOT NULL,
    CONSTRAINT pk_ciudades PRIMARY KEY (ciud_ID),
    INDEX idx_ciud_pais (ciud_pais_ID),
    CONSTRAINT fk_ciudades_paises FOREIGN KEY (ciud_pais_ID)
        REFERENCES PAISES (pais_ID)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 4. Tabla LOCALIZACIONES 
CREATE TABLE LOCALIZACIONES (
    localiz_ID INT NOT NULL AUTO_INCREMENT,
    localiz_ciudad_ID INT NOT NULL,
    localiz_direccion VARCHAR(120) NOT NULL,
    CONSTRAINT pk_localizaciones PRIMARY KEY (localiz_ID),
    INDEX idx_localiz_ciudad (localiz_ciudad_ID),
    CONSTRAINT fk_localizaciones_ciudades FOREIGN KEY (localiz_ciudad_ID)
        REFERENCES CIUDADES (ciud_ID)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 5. Tabla DEPARTAMENTOS 
CREATE TABLE DEPARTAMENTOS (
    dpto_ID INT NOT NULL AUTO_INCREMENT,
    dpto_nombre VARCHAR(60) NOT NULL,
    dpto_localiz_ID INT NOT NULL,
    CONSTRAINT pk_departamentos PRIMARY KEY (dpto_ID),
    INDEX idx_dpto_localiz (dpto_localiz_ID),
    CONSTRAINT fk_departamentos_localizaciones FOREIGN KEY (dpto_localiz_ID)
        REFERENCES LOCALIZACIONES (localiz_ID)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 6. Tabla EMPLEADOS 
CREATE TABLE EMPLEADOS (
    empl_ID INT NOT NULL AUTO_INCREMENT,
    empl_primer_nombre VARCHAR(40) NOT NULL,
    empl_segundo_nombre VARCHAR(40) NULL,
    empl_email VARCHAR(100) NOT NULL UNIQUE,
    empl_fecha_nac DATE NOT NULL,
    empl_sueldo DECIMAL(12, 2) NOT NULL,
    empl_comision DECIMAL(5, 2) DEFAULT 0.00,
    empl_cargo_ID INT NOT NULL,
    empl_Gerente_ID INT NULL,
    empl_dpto_ID INT NOT NULL,
    empl_estado VARCHAR(15) NOT NULL DEFAULT 'ACTIVO',
    CONSTRAINT pk_empleados PRIMARY KEY (empl_ID),
    INDEX idx_empl_cargo (empl_cargo_ID),
    INDEX idx_empl_gerente (empl_Gerente_ID),
    INDEX idx_empl_dpto (empl_dpto_ID),
    CONSTRAINT fk_empleados_cargos FOREIGN KEY (empl_cargo_ID)
        REFERENCES CARGOS (cargo_ID)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_empleados_gerente FOREIGN KEY (empl_Gerente_ID)
        REFERENCES EMPLEADOS (empl_ID)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT fk_empleados_departamentos FOREIGN KEY (empl_dpto_ID)
        REFERENCES DEPARTAMENTOS (dpto_ID)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 7. Tabla HISTORICO 
CREATE TABLE HISTORICO (
    emphist_ID INT NOT NULL AUTO_INCREMENT,
    emphist_empl_ID INT NOT NULL,
    emphist_fecha_retiro DATE NOT NULL,
    emphist_cargo_ID INT NOT NULL,
    emphist_dpto_ID INT NOT NULL,
    CONSTRAINT pk_historico PRIMARY KEY (emphist_ID),
    INDEX idx_hist_empl (emphist_empl_ID),
    INDEX idx_hist_cargo (emphist_cargo_ID),
    INDEX idx_hist_dpto (emphist_dpto_ID),
    CONSTRAINT fk_historico_empleados FOREIGN KEY (emphist_empl_ID)
        REFERENCES EMPLEADOS (empl_ID)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_historico_cargos FOREIGN KEY (emphist_cargo_ID)
        REFERENCES CARGOS (cargo_ID)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_historico_departamentos FOREIGN KEY (emphist_dpto_ID)
        REFERENCES DEPARTAMENTOS (dpto_ID)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;