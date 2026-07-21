# utncoin-api (Jakarta EE 10 / WildFly)

Version Jakarta EE del servicio **UTNGolCoin**, migrada desde Spring Boot. Funcionalmente es la misma API: mismos endpoints, mismas reglas de negocio (HU1–HU18), mismo formato de errores y mismos JWT.

## Requisitos

- Java 17
- Maven 3.8+
- WildFly 30 o superior (Jakarta EE 10)
- PostgreSQL con la base `utncoin_db` creada:

```sql
CREATE DATABASE utncoin_db;
```

## Configuracion de WildFly (una sola vez)

### 1. Instalar el driver de PostgreSQL como modulo

Descargar el jar del driver (por ejemplo `postgresql-42.7.3.jar` desde https://jdbc.postgresql.org/download/) y, con WildFly corriendo, abrir la consola CLI:

```
$WILDFLY_HOME/bin/jboss-cli.sh --connect        (Linux/Mac)
%WILDFLY_HOME%\bin\jboss-cli.bat --connect      (Windows)
```

Dentro del CLI ejecutar (ajustar la ruta al jar):

```
module add --name=org.postgresql --resources=/ruta/al/postgresql-42.7.3.jar --dependencies=jakarta.api,jakarta.transaction.api

/subsystem=datasources/jdbc-driver=postgresql:add(driver-name=postgresql,driver-module-name=org.postgresql,driver-class-name=org.postgresql.Driver)
```

### 2. Crear el datasource `UtncoinDS`

En el mismo CLI (ajustar usuario/contrasena si no son postgres/postgres):

```
data-source add --name=UtncoinDS --jndi-name=java:/UtncoinDS --driver-name=postgresql --connection-url=jdbc:postgresql://localhost:5432/utncoin_db --user-name=postgres --password=postgres --enabled=true

data-source test-connection-in-pool --name=UtncoinDS
```

Si el test devuelve `true`, el datasource quedo bien configurado. Este JNDI (`java:/UtncoinDS`) es el que referencia `src/main/resources/META-INF/persistence.xml`.

## Compilar y desplegar

```
mvn clean package
```

Copiar el WAR generado al servidor:

```
cp target/utncoin-api.war $WILDFLY_HOME/standalone/deployments/
```

O desplegar por CLI: `deploy target/utncoin-api.war`.

### Puerto 8081 (como en la version Spring)

WildFly escucha por defecto en el 8080, que es justo el puerto del servicio de Estadisticas. Para que esta API quede en el 8081 igual que antes, arrancar WildFly con offset de 1:

```
$WILDFLY_HOME/bin/standalone.sh -Djboss.socket.binding.port-offset=1
```

Gracias al `jboss-web.xml` (context-root `/`), las URLs quedan identicas a la version Spring:

```
POST http://localhost:8081/api/auth/registro
POST http://localhost:8081/api/auth/login
POST http://localhost:8081/api/auth/logout
POST http://localhost:8081/api/usuarios/{id}/predicciones
GET  http://localhost:8081/api/usuarios/{id}/predicciones
GET  http://localhost:8081/api/usuarios/{id}/saldo
GET  http://localhost:8081/api/usuarios/{id}/transacciones
GET  http://localhost:8081/api/ranking
POST http://localhost:8081/api/liquidacion/resultado
GET  http://localhost:8081/api/usuarios          (solo ADMINISTRADOR)
PUT  http://localhost:8081/api/usuarios/{id}/rol (solo ADMINISTRADOR)
GET  http://localhost:8081/api/auditoria         (solo ADMINISTRADOR)
```

## Configuracion de la aplicacion

Los valores de negocio y del JWT estan en `src/main/resources/application.properties` y se pueden sobreescribir sin recompilar usando propiedades de sistema al arrancar WildFly, por ejemplo:

```
standalone.sh -Djboss.socket.binding.port-offset=1 -Dapp.jwt.secret=otro-secreto-largo -Dapp.estadisticas.base-url=http://localhost:8080
```

## Equivalencias de la migracion

| Spring Boot | Jakarta EE |
|---|---|
| `@RestController` + `@RequestMapping` | Recursos JAX-RS (`@Path`, `@GET`, `@POST`...) en `resource/` |
| Spring Data JPA (`JpaRepository`) | Repositorios con `EntityManager` y JPQL en `repository/` |
| `@Service` + `@Transactional` (Spring) | `@ApplicationScoped` + `jakarta.transaction.Transactional` |
| `@Value("${...}")` | `AppConfig` (lee `application.properties` + system properties) |
| Spring Security (`SecurityFilterChain`) | `JwtAuthFilter` (autenticacion) + `AuthorizationFilter` (reglas por ruta) |
| `BCryptPasswordEncoder` (Spring Security) | `BCryptPasswordEncoder` propio con `at.favre.lib:bcrypt` (hashes compatibles) |
| `RestTemplate` | Cliente Jakarta REST (`ClientBuilder`) en `EstadisticasClientImpl` |
| `@RestControllerAdvice` | `ExceptionMapper`s en `exception/mapper/` |
| `application.properties` (datasource) | `persistence.xml` + datasource JNDI `java:/UtncoinDS` en WildFly |
| Jackson (JSON) | JSON-B (Yasson, incluido en WildFly) |

## Notas

- Las reglas de autorizacion replican exactamente las de la version Spring, incluyendo que **todo lo que cuelga de `/api/usuarios/**` requiere rol ADMINISTRADOR** (eso abarca tambien `/saldo`, `/transacciones` y `/predicciones`). Si en la version Spring un usuario normal podia usar esos endpoints era porque ese detalle estaba pendiente; si quieren abrirlos al usuario autenticado dueno del recurso, se ajusta en `AuthorizationFilter`.
- Los hashes BCrypt existentes en la base (generados por Spring) siguen funcionando: son el mismo formato `$2a$`.
- La blacklist de tokens del logout sigue siendo en memoria; se pierde al reiniciar el servidor (igual que antes).
- Los tests unitarios (`mvn test`) no necesitan WildFly: son Mockito puro.
