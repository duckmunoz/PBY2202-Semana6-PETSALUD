
# PETSALUD - Desarrollo Backend II

## Información del proyecto

- Estudiante: Patricio Muñoz
- Carrera: Analista Programador Computacional
- Institución: Duoc UC
- Asignatura: Desarrollo Backend II (PBY2202)
- Evaluación: Sumativa Semana 6 - Forma B

## Descripción

Backend REST para la Clínica Veterinaria PETSALUD,
orientado a la gestión de usuarios, mascotas, citas,
expedientes médicos, productos, ventas, notificaciones
y recompensas.

El proyecto utiliza el backend proporcionado por el
docente, incorporando mejoras de seguridad, validaciones
de negocio y pruebas automatizadas.

## Tecnologías utilizadas

- Java 21 LTS (compilación compatible con Java 17)
- Spring Boot 3.3.6
- Spring Security
- Spring Data JPA
- Hibernate
- MySQL
- H2 Database
- Maven Wrapper
- JUnit 5
- Mockito
- MockMvc
- Spring Security Test
- JaCoCo
- Postman

## Requisitos

- JDK 17 o superior.
- MySQL Server.
- Git.
- IDE compatible con Java.

Maven Wrapper está incluido en el repositorio.

## Configuración de la base de datos

Crear una base de datos MySQL:

```sql
CREATE DATABASE IF NOT EXISTS petsalud_semana6
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

Hibernate genera las tablas automáticamente
al iniciar la aplicación.

## Variables de entorno

Configurar las credenciales en PowerShell:

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", (Read-Host "Clave MySQL" -AsSecureString)).Password
```

Las credenciales reales no deben almacenarse
en el repositorio.

## Ejecución del backend

En Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

En Linux o macOS:

```bash
./mvnw spring-boot:run
```

URL base:

http://localhost:8080

## Seguridad implementada

- Autenticación HTTP Basic.
- Almacenamiento de contraseñas mediante BCrypt.
- Autorización basada en roles.
- Autorización por propietario mediante AccesoService.
- Restricciones mediante @PreAuthorize.
- Sesiones STATELESS.
- Protección de contraseñas en respuestas JSON.
- Prevención de escalamiento de privilegios.
- Denegación de rutas no contempladas.

El registro público asigna exclusivamente el rol CLIENTE.
Los perfiles privilegiados de demostración se asignan
mediante un operador autorizado de la base de datos local.

## Roles y permisos

| Funcionalidad | CLIENTE | VETERINARIO | ADMIN |
|---|---|---|---|
| Consultar perfil propio | Sí | Sí | Sí |
| Listar usuarios | No | No | Sí |
| Registrar mascotas | Propias | No | Sí |
| Consultar mascotas | Propias | Sí | Sí |
| Agendar citas | Propias | No | Sí |
| Actualizar estado de citas | No | Asignadas | Sí |
| Consultar expedientes médicos | No | Sí | Sí |
| Crear expedientes médicos | No | Sí | Sí |
| Consultar productos | Sí | Sí | Sí |
| Administrar productos | No | No | Sí |
| Consultar ventas | Propias | No | Sí |
| Registrar ventas | No | No | Sí |

## Endpoints principales

| Método | Endpoint |
|---|---|
| POST | /api/usuarios/registro |
| GET | /api/usuarios |
| GET | /api/usuarios/{id} |
| POST | /api/mascotas/propietario/{id} |
| GET | /api/mascotas/{id} |
| POST | /api/citas |
| GET | /api/citas/{id} |
| PUT | /api/citas/{id}/estado |
| POST | /api/expedientes |
| GET | /api/expedientes/mascota/{id} |
| GET | /api/productos |
| POST | /api/ventas |
| GET | /api/ventas |

Las rutas protegidas requieren autenticación Basic Auth.

## Ejecución de pruebas automatizadas

Las pruebas utilizan H2 en memoria y no requieren
una instancia MySQL activa.

```powershell
.\mvnw.cmd clean test
```

Para ejecutar una clase específica:

```powershell
.\mvnw.cmd "-Dtest=CitaServiceTest" test
```

## Generación del reporte JaCoCo

```powershell
.\mvnw.cmd clean verify
```

Abrir el reporte HTML:

```powershell
Invoke-Item .\target\site\jacoco\index.html
```

Los reportes de ejecución se generan en:

- target/surefire-reports/
- target/site/jacoco/

## Resultados obtenidos

| Clase de prueba | Pruebas aprobadas |
|---|---:|
| BackendpetsaludApplicationTests | 1 |
| CitaServiceTest | 17 |
| MascotaServiceTest | 16 |
| ExpedienteMedicoServiceTest | 16 |
| VentaServiceTest | 18 |
| UsuarioServiceTest | 21 |
| AccesoServiceTest | 23 |
| SecurityTest | 25 |
| PetsaludIntegrationTest | 7 |
| Total | 144 |

- Fallos: 0
- Errores: 0
- Pruebas omitidas: 0
- Tasa de aprobación: 100%

## Cobertura de código

| Componente | Instrucciones | Ramas |
|---|---:|---:|
| CitaServiceImpl | 97% | 83% |
| MascotaServiceImpl | 100% | 100% |
| ExpedienteMedicoServiceImpl | 100% | 100% |
| VentaServiceImpl | 100% | 100% |
| UsuarioServiceImpl | 100% | 100% |
| Seguridad | 100% | 89% |
| Proyecto completo | 75% | 92% |

Adicionalmente, se aprobaron 11 escenarios manuales
de autenticación y autorización mediante Postman
con el backend conectado a MySQL.

## Estructura del proyecto

```text
backendpetsalud/
├── .mvn/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/petsalud/backendpetsalud/
│   │   │       ├── controller/
│   │   │       ├── entity/
│   │   │       ├── repository/
│   │   │       ├── security/
│   │   │       └── service/
│   │   └── resources/
│   └── test/
│       ├── java/
│       │   └── com/petsalud/backendpetsalud/
│       │       ├── service/
│       │       ├── security/
│       │       └── integration/
│       └── resources/
├── pom.xml
├── mvnw
├── mvnw.cmd
├── .gitignore
└── README.md
```

## Mejoras implementadas

- Validación de disponibilidad de citas.
- Validación de estados de citas.
- Cancelación lógica de citas.
- Validación de propietarios y veterinarios.
- Validación de registros clínicos.
- Control de stock y precios.
- Gestión transaccional de ventas.
- Corrección de incompatibilidad con listas inmutables.
- Protección de relaciones y contraseñas en JSON.

## Limitaciones y mejoras futuras

- Implementar HTTPS para proteger las credenciales
  durante su transmisión.
- Revisar la protección CSRF para clientes web.
- Incorporar control de concurrencia en citas e inventario.
- Ampliar la cobertura de controladores y servicios secundarios.
- Incorporar pruebas específicas de rollback transaccional.
- Refinar los permisos clínicos y los datos personales
  expuestos mediante entidades relacionadas.
- Implementar DTO y manejo centralizado de excepciones.

La cobertura obtenida no implica ausencia total de defectos.

## Contexto académico

Proyecto desarrollado para la evaluación sumativa
de la Semana 6 de Desarrollo Backend II,
sobre el código base proporcionado por Duoc UC.
