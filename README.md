# SistemaContable ERP

<div align="center">

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3.5-6DB33F?style=for-the-badge&logo=spring&logoColor=white)
![Bootstrap](https://img.shields.io/badge/Bootstrap-5.3-7952B3?style=for-the-badge&logo=bootstrap&logoColor=white)
![Apache POI](https://img.shields.io/badge/Apache_POI-5.3-D22128?style=for-the-badge&logo=apache&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.8+-C71A36?style=for-the-badge&logo=apache-maven&logoColor=white)

**Sistema de contabilidad profesional para Honduras**  
Catálogo NIIF/SAT · Pólizas de Diario · Reportes · Exportación Excel

[Ver Demo](#-primer-acceso) · [Reportar Bug](issues) · [Solicitar Feature](issues)

</div>

---

## Índice

- [Características](#-características)
- [Stack Tecnológico](#-stack-tecnológico)
- [Requisitos](#-requisitos-previos)
- [Instalación](#-instalación)
- [Primer Acceso](#-primer-acceso)
- [Módulos del Sistema](#-módulos-del-sistema)
- [Estructura del Proyecto](#-estructura-del-proyecto)
- [Configuración](#-configuración)
- [Migración a Base de Datos](#-migración-a-base-de-datos)
- [Seguridad](#-notas-de-seguridad)
- [Licencia](#-licencia)

---

## ✨ Características

| Módulo | Descripción |
|--------|-------------|
| **Catálogo de Cuentas** | 88 cuentas NIIF/SAT pre-cargadas, estructura jerárquica 6 niveles, agregar cuentas manuales |
| **Pólizas de Diario** | 8 tipos de póliza, numeración automática `001-2026-05`, AJAX lookup por código |
| **Partida Doble** | Validación en tiempo real — el botón "Guardar" se activa solo si DEBE = HABER |
| **Libro Diario** | Filtro por rango de fechas, impresión `@media print`, exportación Excel |
| **Balanza de Comprobación** | Saldos deudores y acreedores por cuenta, totales automáticos |
| **Estado de Resultados** | Ingresos → Costos → Gastos → Utilidad Neta, exportación Excel |
| **Impresión de Pólizas** | Encabezado institucional, tabla de movimientos, área de firmas (A4) |
| **Multi-Empresa** | Sesión por empresa, catálogo y asientos aislados por `empresaId` |
| **Seguridad** | Spring Security, roles (ADMIN / CONTADOR / CONSULTOR), sesión 1 hora |
| **Sin Base de Datos** | Persistencia en archivos JSON — instala y ejecuta sin configurar nada |

---

## 🛠️ Stack Tecnológico

```
Backend     : Spring Boot 3.3.5 · Java 17
Seguridad   : Spring Security 6
Frontend    : Thymeleaf 3 · Bootstrap 5.3.3 · Bootstrap Icons 1.11
Persistencia: Jackson (archivos JSON)
Exportación : Apache POI 5.3.0 (Excel .xlsx)
Build       : Apache Maven 3.8+
```

---

## 📋 Requisitos Previos

- **Java 17** o superior — [Descargar](https://adoptium.net/)
- **Maven 3.8+** — [Descargar](https://maven.apache.org/) *(opcional, incluido el wrapper)*
- Navegador moderno (Chrome, Firefox, Edge)
- No requiere base de datos ni servidor externo

---

## 🚀 Instalación

### 1. Clonar el repositorio

```bash
git clone https://github.com/cesss239zzz/sistemacontable.git
cd sistemacontable
```

### 2. Ejecutar con Maven Wrapper

```bash
# Windows
mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

> La carpeta `data/` se crea automáticamente al iniciar. No necesitas crear nada manualmente.

### 3. Abrir en el navegador

```
http://localhost:8080
```

---

## 🔑 Primer Acceso

El sistema detecta automáticamente si no hay usuarios registrados y te redirige al formulario de setup inicial:

```
1. http://localhost:8080  →  redirige a /registro
2. Crear usuario administrador (username + email + password)
3. Crear la primera empresa (nombre, RTN, moneda)
4. ¡Listo! El catálogo de 88 cuentas NIIF se genera automáticamente
```

### Credenciales por defecto (si usas los datos de ejemplo)

```
Usuario  : cesar
Password : 123456
```

> ⚠️ Cambia estas credenciales antes de usar en producción.

---

## 📊 Módulos del Sistema

### 📁 Catálogo de Cuentas — `/cuentas`

- **Auto-inicializado** con 88 cuentas estándar NIIF/SAT para Honduras
- Estructura de 6 niveles con codificación decimal (`1.1.1.03.01`)
- Tipos: Activo, Pasivo, Patrimonio, Ingreso, Costo, Gasto
- Naturaleza: Deudora / Acreedora
- Cuentas Mayores (agrupadoras) bloqueadas en asientos

```
1    ACTIVOS
1.1    Activos Corrientes
1.1.1    Efectivo y Equivalentes
1.1.1.01   Caja General
1.1.1.03   Bancos
1.1.1.03.01  Banco Banpaís Cta. Cte.
1.1.1.03.02  Banco Atlántida Cta. Cte.
...
6.1.1.13   Mantenimiento y Reparaciones
```

### 📝 Pólizas de Diario — `/partidas`

**Tipos de póliza disponibles:**

| Tipo | Uso |
|------|-----|
| Ingreso | Ventas y cobros |
| Egreso | Pagos y egresos |
| Diario | Partidas generales |
| Ajuste | Correcciones contables |
| Nota Bancaria | Movimientos bancarios |
| Costo | Registro de costos |
| Apertura | Apertura de libros |
| Cierre | Cierre de ejercicio |

**Flujo de captura:**
1. Número de póliza auto-generado: `001-2026-05`
2. Escribes el código de cuenta (ej. `1.1.1.01`)
3. AJAX busca y muestra el nombre instantáneamente
4. El indicador de balance se actualiza en tiempo real
5. "Guardar" se activa solo cuando DEBE = HABER exacto

### 📈 Reportes — `/reportes`

| Reporte | Ruta | Excel |
|---------|------|-------|
| Libro Diario | `/reportes/libro-diario` | ✅ |
| Balanza de Comprobación | `/reportes/balanza` | ✅ |
| Estado de Resultados | `/reportes/estado-resultados` | — |
| Catálogo de Cuentas | — | ✅ `/reportes/exportar/catalogo` |

---

## 📂 Estructura del Proyecto

```
sistemacontable/
├── src/
│   └── main/
│       ├── java/com/victorgym/sistemacontable/
│       │   ├── config/
│       │   │   └── SecurityConfig.java          # Spring Security
│       │   ├── controller/
│       │   │   ├── ApiController.java           # REST: /api/cuentas/buscar
│       │   │   ├── AuthController.java          # /registro
│       │   │   ├── CuentaController.java        # /cuentas
│       │   │   ├── EmpresaController.java       # /seleccionar-empresa, /dashboard
│       │   │   ├── LoginController.java         # /login
│       │   │   ├── PartidaController.java       # /partidas
│       │   │   └── ReporteController.java       # /reportes
│       │   ├── dto/
│       │   │   ├── AsientoRequestDTO.java
│       │   │   ├── DetallePartidaDTO.java
│       │   │   ├── DetalleRequestDTO.java
│       │   │   ├── EstadoResultadosDTO.java
│       │   │   ├── FilaBalanzaDTO.java
│       │   │   └── PartidaFormDTO.java
│       │   ├── model/
│       │   │   ├── enums/
│       │   │   │   ├── EstadoAsiento.java
│       │   │   │   ├── NaturalezaCuenta.java
│       │   │   │   ├── Rol.java
│       │   │   │   ├── TipoCuenta.java
│       │   │   │   └── TipoPoliza.java
│       │   │   ├── AsientoContable.java
│       │   │   ├── Cuenta.java
│       │   │   ├── DetalleAsiento.java
│       │   │   ├── Empresa.java
│       │   │   └── Usuario.java
│       │   └── service/
│       │       ├── impl/
│       │       │   ├── AsientoContableServiceImpl.java
│       │       │   ├── AuthServiceImpl.java
│       │       │   ├── CuentaServiceImpl.java
│       │       │   ├── EmpresaServiceImpl.java
│       │       │   └── ReporteServiceImpl.java
│       │       ├── ArchivoService.java          # Capa de persistencia JSON
│       │       ├── AsientoContableService.java
│       │       ├── AuthService.java
│       │       ├── CuentaService.java
│       │       ├── EmpresaService.java
│       │       ├── ReporteService.java
│       │       └── UsuarioDetailsService.java
│       └── resources/
│           ├── templates/
│           │   ├── reportes/
│           │   │   ├── balanza-comprobacion.html
│           │   │   ├── estado-resultados.html
│           │   │   ├── index.html
│           │   │   └── libro-diario.html
│           │   ├── catalogo-cuentas.html
│           │   ├── dashboard.html
│           │   ├── lista-partidas.html
│           │   ├── login.html
│           │   ├── nueva-empresa.html
│           │   ├── partidas.html
│           │   ├── registro.html
│           │   ├── seleccionar-empresa.html
│           │   └── ver-partida.html
│           └── application.properties
├── data/                                        # ← Generado en ejecución (no versionado)
│   ├── usuarios.json
│   ├── empresas.json
│   ├── cuentas.json
│   └── asientos.json
├── docs/
│   └── screenshots/
├── .gitignore
├── mvnw / mvnw.cmd
├── pom.xml
└── README.md
```

---

## ⚙️ Configuración

```properties
# src/main/resources/application.properties

# Directorio donde se guardan los archivos JSON
app.data.dir=data

# Cache de Thymeleaf (false en desarrollo)
spring.thymeleaf.cache=false

# Tiempo de sesión
server.servlet.session.timeout=3600s

# Nombre de la aplicación
spring.application.name=SistemaContable ERP
```

---

## 🗄️ Migración a Base de Datos

El proyecto está diseñado para migrar fácilmente a SQL Server, MySQL o PostgreSQL:

1. **Descomentar** en `pom.xml`:
   ```xml
   <dependency>
       <groupId>org.springframework.boot</groupId>
       <artifactId>spring-boot-starter-data-jpa</artifactId>
   </dependency>
   ```

2. **Agregar** el driver de la base de datos (ej. SQL Server):
   ```xml
   <dependency>
       <groupId>com.microsoft.sqlserver</groupId>
       <artifactId>mssql-jdbc</artifactId>
       <scope>runtime</scope>
   </dependency>
   ```

3. **Implementar** los repositorios stub en `repository/` con las interfaces JPA

4. **Reemplazar** las implementaciones `*ServiceImpl` para usar los repositorios JPA en lugar de `ArchivoService`

5. **Configurar** `application.properties` con la cadena de conexión

---

## 🔐 Notas de Seguridad

> ⚠️ **Solo para Desarrollo**
>
> Este proyecto usa `NoOpPasswordEncoder` (contraseñas en texto plano). Para un entorno de producción:
>
> 1. Cambiar a `BCryptPasswordEncoder` en `SecurityConfig.java`
> 2. Migrar contraseñas existentes en `usuarios.json` a hash BCrypt
> 3. Configurar HTTPS
> 4. Usar base de datos en lugar de archivos JSON
> 5. Configurar variables de entorno para credenciales sensibles

---

## 📸 Capturas de Pantalla

> *Agrega tus capturas en `docs/screenshots/` y actualiza estas rutas*

| Dashboard | Catálogo de Cuentas |
|:---------:|:-------------------:|
| ![Dashboard](docs/screenshots/dashboard.png) | ![Catálogo](docs/screenshots/catalogo.png) |

| Nueva Póliza (validación en tiempo real) | Estado de Resultados |
|:----------------------------------------:|:--------------------:|
| ![Póliza](docs/screenshots/poliza.png) | ![E/R](docs/screenshots/estado-resultados.png) |

| Póliza para impresión (con firmas) | Balanza de Comprobación |
|:----------------------------------:|:-----------------------:|
| ![Impresión](docs/screenshots/imprimir-poliza.png) | ![Balanza](docs/screenshots/balanza.png) |

---

## 🤝 Contribuir

Las contribuciones son bienvenidas. Para cambios importantes:

1. Haz fork del repositorio
2. Crea una rama: `git checkout -b feature/nueva-funcionalidad`
3. Commit: `git commit -m 'feat: agregar nueva funcionalidad'`
4. Push: `git push origin feature/nueva-funcionalidad`
5. Abre un Pull Request

---

## 📄 Licencia

Distribuido bajo la **Licencia MIT**.

```
MIT License

Copyright (c) 2026

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software.
```

---

<div align="center">

Desarrollado con Java · Spring Boot · Bootstrap · ☕

*"La contabilidad ordenada es el reflejo de un negocio sano."*

</div>
