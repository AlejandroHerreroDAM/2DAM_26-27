# Guía paso a paso: API REST con Spring, login y código de acceso por email

Esta guía enseña a diseñar una API REST con Spring Boot en la que:

- El **GET de recetas es público**.
- El **POST y el PUT requieren autenticación**.
- El usuario inicia sesión con nombre de usuario y contraseña.
- Después recibe un código temporal por correo y solo obtiene una sesión autenticada si lo verifica.
- El recurso REST no es un objeto plano: una receta contiene listas de ingredientes, pasos y etiquetas.

La explicación se centra en entender qué responsabilidad tiene cada pieza y por qué se separa así. Los fragmentos están pensados para adaptarse al proyecto `primerSpring`, que ya incluye Spring MVC, JPA, H2, Spring Mail, Spring Crypto y una anotación `@RequiresAuth`. No es necesario añadir Spring Security completo para aprender el flujo con sesión e interceptor, aunque para una aplicación real sí es preferible usar Spring Security.

> **Suposición importante:** “autenticación por correo” significa un segundo paso después de la contraseña (código temporal enviado a la dirección del usuario). No es lo mismo que “activar la cuenta por email”: la activación verifica la dirección una vez durante el registro; el código de este tutorial verifica cada inicio de sesión.

---

## 1. Antes de empezar: qué vamos a construir

### 1.1 Registro, activación y flujo de acceso

Antes del primer acceso, el usuario debe activar su cuenta. Después, cada autenticación tendrá dos pasos:

1. El usuario se registra con email y contraseña.
2. El servidor crea la cuenta como no activada y envía un enlace con un código temporal.
3. El usuario confirma el enlace; el servidor activa la cuenta si el código sigue vigente.
4. El cliente envía `username` y `password` a `POST /api/auth/login`.
5. El servidor comprueba la contraseña almacenada mediante un hash seguro y que la cuenta esté activada.
6. Si ambos controles pasan, genera un código aleatorio de seis cifras, guarda su hash con una caducidad y envía el código de acceso al email del usuario.
7. El servidor responde que hace falta verificar el código, pero **todavía no autentica** al usuario.
8. El cliente envía el código a `POST /api/auth/verify-email-code`.
9. El servidor valida que el código corresponda al intento pendiente, no haya expirado y no se haya superado el límite de intentos.
10. Solo entonces el servidor crea una sesión autenticada.
11. El cliente conserva la cookie de sesión y la envía en las peticiones protegidas.

Si una contraseña correcta bastara para crear la sesión antes de comprobar el correo, el segundo factor no serviría: alguien podría saltarse la verificación y llamar directamente al POST o PUT.

### 1.2 Qué quiere decir “público” y “protegido”

En esta API:

| Operación | Ruta | Acceso |
|---|---|---|
| Leer todas las recetas | `GET /api/recetas` | Público |
| Leer una receta | `GET /api/recetas/{id}` | Público |
| Crear una receta | `POST /api/recetas` | Requiere sesión autenticada |
| Reemplazar una receta | `PUT /api/recetas/{id}` | Requiere sesión autenticada |

Que GET sea público no significa que el resto de rutas lo sean. Se debe comprobar cada método HTTP, no asumir que proteger un controlador o una página web protege automáticamente toda la API.

### 1.3 Qué es una sesión

En el enfoque de esta guía, el servidor guarda el estado de autenticación asociado a una sesión HTTP. El navegador recibe una cookie como `JSESSIONID` y la envía en las siguientes peticiones.

La cookie no debe contener la contraseña, el código, ni una entidad JPA. El servidor guarda en la sesión solo un identificador simple, por ejemplo `usuarioId`. En producción, se necesita HTTPS y una configuración segura de cookies; más adelante se explican CSRF y otras limitaciones de este enfoque.

---

## 2. Preparar el proyecto y las dependencias

### 2.1 Comprueba el entorno

El proyecto de ejemplo usa Maven. Desde la carpeta del proyecto, comprueba que compile y arranque antes de cambiar nada:

```powershell
.\mvnw.cmd test
```

La configuración existente usa Java 25. Utiliza una versión de Java compatible con el `pom.xml` y con el Spring Boot de tu proyecto.

### 2.2 Dependencias necesarias

Para este ejemplo hacen falta:

- Spring Web MVC: recibir peticiones REST.
- Spring Data JPA y H2: guardar usuarios, códigos y recetas durante el desarrollo.
- Spring Mail: enviar el código por email.
- Spring Security Crypto: codificar contraseñas y códigos.
- Bean Validation: validar los datos JSON.
- Spring Boot Test: probar la aplicación.

El proyecto `primerSpring` ya tiene la mayoría. Comprueba el `pom.xml` antes de añadir dependencias duplicadas. Si falta validación, añade el starter correspondiente a la versión de Spring Boot que use el proyecto:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```

No añadas Spring Security completo a mitad del tutorial si vas a implementar el interceptor didáctico: sus filtros pueden cambiar el comportamiento de las rutas y de las sesiones. Para un sistema de producción, en cambio, Spring Security es la opción recomendada.

### 2.3 Organización de paquetes sugerida

Una estructura clara podría ser:

```text
org.example.recetario
├── data
│   ├── entity
│   └── repository
├── domain
│   ├── model
│   └── service
└── ui
    ├── config
    ├── controller
    ├── dto
    ├── errors
    └── security
```

No hace falta mover todo el proyecto actual para seguir la guía. Lo importante es mantener la dirección de las dependencias:

```text
Controller -> Service -> Repository -> Database
```

El controlador no debería contener las reglas principales del negocio ni manipular directamente tablas. El repositorio no debería decidir qué usuario tiene permiso para modificar un recurso.

---

## 3. Diseñar el recurso anidado

Usaremos una **receta** como recurso REST. Una receta contiene:

- Un título y una descripción.
- Una lista de ingredientes, cada uno con nombre y cantidad.
- Una lista ordenada de pasos.
- Una lista de etiquetas, por ejemplo `vegetariana` o `postre`.

Ejemplo JSON:

```json
{
  "id": 17,
  "titulo": "Tortilla de patata",
  "descripcion": "Receta sencilla para cuatro personas",
  "ingredientes": [
    { "nombre": "Patatas", "cantidad": "600 g" },
    { "nombre": "Huevos", "cantidad": "6 unidades" }
  ],
  "pasos": [
    { "numero": 1, "instruccion": "Pelar y cortar las patatas." },
    { "numero": 2, "instruccion": "Cocinarlas y mezclarlas con el huevo." }
  ],
  "etiquetas": ["tradicional", "comida"]
}
```

Este JSON es un documento con objetos anidados y listas. No es una lista de campos sin relación. Una buena API define expresamente cuáles son esos objetos y valida sus datos.

### 3.1 Separar entidad de base de datos y JSON de la API

Una entidad JPA describe cómo se guarda un objeto en la base de datos. Un DTO describe qué forma tienen los datos que la API acepta o devuelve. Aunque se parezcan, cumplen funciones distintas.

Separarlos evita, entre otras cosas:

- Exponer accidentalmente el hash de contraseña, el código de verificación u otros campos internos.
- Permitir que el cliente elija propiedades que solo debería decidir el servidor, como el dueño de la receta.
- Acoplar el formato público de la API al esquema de tablas.

### 3.2 DTOs de entrada

Define las peticiones que el cliente puede enviar. Los nombres pueden ajustarse a las convenciones del proyecto:

Cada record público debe ir en su propio archivo `.java` con el nombre correspondiente (`IngredienteRequest.java`, `PasoRequest.java`, etc.). Se agrupan aquí solo para explicar el diseño.

```java
package org.example.recetario.ui.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record IngredienteRequest(
        @NotBlank
        @Size(max = 100)
        String nombre,

        @NotBlank
        @Size(max = 50)
        String cantidad
) {}

public record PasoRequest(
        @NotNull
        @Positive
        Integer numero,

        @NotBlank
        @Size(max = 1000)
        String instruccion
) {}

public record RecetaRequest(
        @NotBlank
        @Size(max = 120)
        String titulo,

        @NotBlank
        @Size(max = 2000)
        String descripcion,

        @NotEmpty
        List<@Valid IngredienteRequest> ingredientes,

        @NotEmpty
        List<@Valid PasoRequest> pasos,

        @NotNull
        List<@NotBlank @Size(max = 40) String> etiquetas
) {}
```

`@Valid` en las listas hace que Spring valide también cada elemento anidado. Sin ello, puede validarse la lista como contenedor, pero no necesariamente los campos de cada ingrediente o paso.

No incluyas `id` ni `usuarioId` en el DTO de creación. El ID lo genera la base de datos y el usuario autenticado se obtiene de la sesión. El cliente no debe poder hacerse pasar por el dueño de otra receta modificando el JSON.

### 3.3 DTO de salida

La respuesta puede incluir el ID y los objetos anidados:

Igual que con los DTO de entrada, cada record público de respuesta debe ir en su propio archivo `.java`.

```java
package org.example.recetario.ui.dto;

import java.util.List;

public record IngredienteResponse(String nombre, String cantidad) {}

public record PasoResponse(Integer numero, String instruccion) {}

public record RecetaResponse(
        Long id,
        String titulo,
        String descripcion,
        List<IngredienteResponse> ingredientes,
        List<PasoResponse> pasos,
        List<String> etiquetas
) {}
```

En una respuesta real, `etiquetas` también podría ser una lista de objetos con su propio ID y nombre. Aquí se usa `List<String>` para que el ejemplo principal se centre en dos tipos de elementos anidados y en las relaciones JPA.

---

## 4. Crear las entidades JPA

### 4.1 Entidad raíz `RecetaEntity`

La entidad raíz contiene las relaciones con ingredientes y pasos:

```java
package org.example.recetario.data.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "recetas")
public class RecetaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(nullable = false, length = 2000)
    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private UserEntity propietario;

    @OneToMany(
            mappedBy = "receta",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("numero ASC")
    private List<PasoEntity> pasos = new ArrayList<>();

    @OneToMany(
            mappedBy = "receta",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<IngredienteEntity> ingredientes = new ArrayList<>();

    @ElementCollection
    @CollectionTable(
            name = "receta_etiquetas",
            joinColumns = @JoinColumn(name = "receta_id")
    )
    @Column(name = "etiqueta", nullable = false, length = 40)
    private List<String> etiquetas = new ArrayList<>();

    protected RecetaEntity() {
        // JPA necesita un constructor sin argumentos.
    }

    public RecetaEntity(String titulo, String descripcion, UserEntity propietario) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.propietario = propietario;
    }

    public void addPaso(PasoEntity paso) {
        pasos.add(paso);
        paso.setReceta(this);
    }

    public void addIngrediente(IngredienteEntity ingrediente) {
        ingredientes.add(ingrediente);
        ingrediente.setReceta(this);
    }

    public void replaceContenido(
            String titulo,
            String descripcion,
            List<PasoEntity> nuevosPasos,
            List<IngredienteEntity> nuevosIngredientes,
            List<String> nuevasEtiquetas
    ) {
        this.titulo = titulo;
        this.descripcion = descripcion;

        pasos.clear();
        nuevosPasos.forEach(this::addPaso);

        ingredientes.clear();
        nuevosIngredientes.forEach(this::addIngrediente);

        etiquetas.clear();
        etiquetas.addAll(nuevasEtiquetas);
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getDescripcion() { return descripcion; }
    public UserEntity getPropietario() { return propietario; }
    public List<PasoEntity> getPasos() { return pasos; }
    public List<IngredienteEntity> getIngredientes() { return ingredientes; }
    public List<String> getEtiquetas() { return etiquetas; }
}
```

Conceptos importantes:

- `@ManyToOne` indica que cada receta tiene un propietario y un usuario puede tener varias recetas.
- `@OneToMany` indica que una receta tiene muchos pasos o ingredientes.
- `mappedBy` señala que la clave foránea está en la entidad hija, en la propiedad `receta`.
- `cascade = CascadeType.ALL` hace que guardar la receta también guarde sus hijos.
- `orphanRemoval = true` elimina de la base de datos los hijos que se quitan de la lista.
- `@ElementCollection` es apropiado para guardar una lista sencilla de valores, como etiquetas de texto.
- Los métodos `addPaso` y `addIngrediente` mantienen ambos lados de la relación. En JPA, cambiar solo la lista del padre no siempre establece la clave foránea de la hija.

En una aplicación real, considera cuidadosamente si eliminar un elemento de la lista debe borrar la fila de la base de datos. `orphanRemoval` es una decisión del modelo, no una anotación que se deba copiar sin pensar.

### 4.2 Entidades hijas

```java
package org.example.recetario.data.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "receta_pasos")
public class PasoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer numero;

    @Column(nullable = false, length = 1000)
    private String instruccion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "receta_id", nullable = false)
    private RecetaEntity receta;

    protected PasoEntity() {}

    public PasoEntity(Integer numero, String instruccion) {
        this.numero = numero;
        this.instruccion = instruccion;
    }

    void setReceta(RecetaEntity receta) {
        this.receta = receta;
    }

    public Integer getNumero() { return numero; }
    public String getInstruccion() { return instruccion; }
}
```

```java
package org.example.recetario.data.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "receta_ingredientes")
public class IngredienteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 50)
    private String cantidad;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "receta_id", nullable = false)
    private RecetaEntity receta;

    protected IngredienteEntity() {}

    public IngredienteEntity(String nombre, String cantidad) {
        this.nombre = nombre;
        this.cantidad = cantidad;
    }

    void setReceta(RecetaEntity receta) {
        this.receta = receta;
    }

    public String getNombre() { return nombre; }
    public String getCantidad() { return cantidad; }
}
```

No devuelvas estas entidades directamente desde un controlador. Las relaciones JPA pueden provocar ciclos de serialización, consultas inesperadas o exposición de datos. Mapea a `RecetaResponse`.

---

## 5. Crear los repositorios

Spring Data genera la implementación del repositorio:

```java
package org.example.recetario.data.repository;

import org.example.recetario.data.entity.RecetaEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RecetaRepository extends JpaRepository<RecetaEntity, Long> {

    @EntityGraph(attributePaths = {"pasos", "ingredientes"})
    List<RecetaEntity> findAll();

    @EntityGraph(attributePaths = {"pasos", "ingredientes"})
    Optional<RecetaEntity> findWithPasosAndIngredientesById(Long id);
}
```

`@EntityGraph` pide que las relaciones necesarias se carguen en la consulta. Sin una estrategia de carga, se puede intentar leer una lista lazy después de cerrar la transacción, lo que produce errores. En proyectos mayores conviene decidir las consultas cuidadosamente y comprobar que no se generan muchas consultas repetidas.

Para usuarios, el repositorio debería permitir buscar por nombre de usuario y comprobar que el email no se repite:

```java
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByName(String name);
    boolean existsByName(String name);
    boolean existsByEmail(String email);
}
```

### 5.1 Tener un usuario de prueba

Antes de probar el login, debe existir un usuario con contraseña codificada y una dirección de correo que puedas consultar en MailHog. Para practicar puedes precargarlo solo en el perfil `dev`:

```java
@Configuration
@Profile("dev")
public class DevelopmentDataLoader {

    @Bean
    ApplicationRunner createDevelopmentUser(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (userRepository.existsByName("demo")) {
                return;
            }

            UserEntity user = new UserEntity();
            user.setName("demo");
            user.setPassword(passwordEncoder.encode("demo-password"));
            user.setEmail("demo@example.com");
            user.setActivado(true);
            userRepository.save(user);
        };
    }
}
```

El ejemplo asume que `UserEntity` tiene constructor/setters adecuados y que los demás campos obligatorios de la entidad se inicializan. No uses estas credenciales en producción. Si el proyecto usa registro público, implementa un endpoint de registro con validación, hash de contraseña, unicidad de nombre/email y una política clara de verificación de email. La verificación de alta de cuenta es distinta del código de acceso de cada login.

Activa el perfil `dev` solo en tu entorno local, por ejemplo ejecutando `.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev`. El `DataLoader` no se ejecutará si ese perfil no está activo.

---

## 6. Configurar la base de datos de desarrollo

El proyecto ya tiene H2 en memoria. Una configuración local de desarrollo podría incluir:

```properties
spring.datasource.url=jdbc:h2:mem:recetariodb
spring.datasource.username=sa
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
spring.jpa.defer-datasource-initialization=true

spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

`create-drop` elimina las tablas al apagar la aplicación. Eso es cómodo para practicar, pero no conserva los datos y no debe usarse como estrategia de migración en producción. Para una base de datos real se suelen usar migraciones versionadas, por ejemplo con Flyway o Liquibase.

---

## 7. Configurar el envío de correo

### 7.1 Probar en local con MailHog

El proyecto contiene instrucciones para ejecutar MailHog. En desarrollo, MailHog captura los mensajes y permite verlos en una interfaz local sin enviarlos a una dirección real.

Ejemplo de propiedades locales:

```properties
spring.mail.host=localhost
spring.mail.port=1025
spring.mail.username=
spring.mail.password=
spring.mail.properties.mail.smtp.auth=false
spring.mail.properties.mail.smtp.starttls.enable=false
```

En producción, usa un proveedor SMTP real y guarda las credenciales fuera del repositorio, por ejemplo en variables de entorno. No subas contraseñas de SMTP, tokens ni claves al control de versiones.

### 7.2 Servicio de correo

El servicio se ocupa de construir y enviar el mensaje. El controlador no debe saber los detalles SMTP:

```java
@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void enviarCodigoAcceso(String destinatario, String codigo) {
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setTo(destinatario);
        mensaje.setSubject("Tu código de acceso");
        mensaje.setText("""
                Tu código de acceso es: %s

                Caduca en 10 minutos. Si no has solicitado este acceso,
                puedes ignorar este mensaje.
                """.formatted(codigo));
        mailSender.send(mensaje);
    }
}
```

Importa `SimpleMailMessage` desde `org.springframework.mail`. Si quieres HTML, usa `MimeMessageHelper`, como en el proyecto existente.

No escribas el código en los logs ni en la consola. Si el envío falla, registra el error técnico de forma segura y devuelve un error apropiado al cliente; no respondas “correo enviado” si no se ha enviado.

---

## 8. Crear los modelos de autenticación

### 8.1 Peticiones y respuestas DTO

```java
public record LoginRequest(
        @NotBlank String username,
        @NotBlank String password
) {}

public record VerifyEmailCodeRequest(
        @NotBlank
        @Pattern(regexp = "\\d{6}")
        String code
) {}

public record LoginStepResponse(
        boolean requiresEmailCode,
        String message
) {}
```

El segundo endpoint no necesita recibir el nombre de usuario ni el ID de usuario. Ya hay un desafío pendiente asociado a la sesión temporal. Aceptar un `userId` del cliente para decidir qué cuenta verificar facilitaría errores de autorización.

Para mensajes que no revelen si un nombre de usuario existe, utiliza respuestas equivalentes ante usuario inexistente y contraseña incorrecta. Esto reduce la posibilidad de enumerar cuentas.

### 8.2 Guardar el desafío temporal

El desafío contiene como mínimo:

- Usuario al que pertenece.
- Hash del código, nunca el código en texto plano.
- Fecha y hora de caducidad.
- Número de intentos fallidos.
- Estado de uso/consumo.

Ejemplo conceptual de entidad:

```java
@Entity
@Table(name = "login_challenges")
public class LoginChallengeEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(nullable = false)
    private String codeHash;

    @Column(nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    private int failedAttempts;

    @Column(nullable = false)
    private boolean consumed;

    protected LoginChallengeEntity() {}

    public LoginChallengeEntity(
            UUID id,
            UserEntity user,
            String codeHash,
            Instant expiresAt
    ) {
        this.id = id;
        this.user = user;
        this.codeHash = codeHash;
        this.expiresAt = expiresAt;
        this.failedAttempts = 0;
        this.consumed = false;
    }

    public boolean isExpired(Instant now) {
        return !expiresAt.isAfter(now);
    }

    public boolean isConsumed() { return consumed; }
    public int getFailedAttempts() { return failedAttempts; }
    public String getCodeHash() { return codeHash; }
    public UserEntity getUser() { return user; }
    public UUID getId() { return id; }

    public void registerFailedAttempt() {
        failedAttempts++;
    }

    public void consume() {
        consumed = true;
    }
}
```

Repositorio:

```java
public interface LoginChallengeRepository
        extends JpaRepository<LoginChallengeEntity, UUID> {
}
```

En producción se puede borrar periódicamente los desafíos expirados. La limpieza no reemplaza la comprobación de caducidad al validar el código.

### 8.3 Configurar el codificador de contraseñas

Usa un `PasswordEncoder` para que no se guarden contraseñas en texto claro. El mismo encoder se utiliza para codificar al registrar y para comparar en el login:

```java
@Configuration
public class PasswordConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

No codifiques la contraseña directamente con SHA-256 ni la guardes sin codificar. BCrypt, Argon2id o PBKDF2 son algoritmos especializados para contraseñas. Si el proyecto ya usa `DelegatingPasswordEncoder`, puedes conservarlo, pero asegúrate de que el algoritmo elegido al codificar también puede verificar el formato guardado.

### 8.4 Registro y activación de la cuenta por email

La activación de cuenta es distinta del código que se pide en cada login:

- **Activación:** se hace una vez después del registro para comprobar que la persona puede recibir correo en esa dirección.
- **Código de acceso:** se envía en cada login correcto como segundo paso de autenticación.

El flujo de activación que implementaremos es:

1. El cliente envía nombre de usuario, email, nombre visible y contraseña a `POST /api/auth/register`.
2. El servidor valida los datos, comprueba la unicidad, codifica la contraseña y crea el usuario con `activado = false`.
3. Genera un token aleatorio de alta entropía, guarda solamente su hash y la fecha de caducidad.
4. Envía un email que contiene un enlace con el identificador del desafío y el token.
5. El enlace abre una pantalla sencilla; esa pantalla envía el identificador y token al backend mediante `POST /api/auth/activate`.
6. El servidor comprueba el hash y la caducidad, marca el token como consumido y la cuenta como activada.
7. El usuario ya puede iniciar el flujo de login con contraseña y código de acceso.

El tiempo de validez debe ser configurable y no estar repetido como un número fijo en distintos métodos. Para el ejemplo usaremos **24 horas**. Puedes elegir otro plazo según el ejercicio o el producto.

#### 8.4.1 Configurar la duración

En `application.properties`:

```properties
# Duración ISO-8601: PT24H = 24 horas. Ejemplos: PT1H, PT30M, P2D.
app.activation.code-ttl=PT24H
```

Inyecta esa propiedad en el servicio:

```java
@Value("${app.activation.code-ttl:PT24H}")
private Duration activationCodeTtl;
```

Importa `java.time.Duration`. El valor después de `:` es el valor por defecto si no se define la propiedad. En un proyecto mayor puede usarse `@ConfigurationProperties` para agrupar y validar toda la configuración.

#### 8.4.2 DTOs de registro y activación

Cada record público debe ir en su propio archivo `.java`.

```java
public record RegisterRequest(
        @NotBlank @Size(min = 3, max = 40) String username,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Size(min = 12, max = 128) String password
) {}

public record ActivateAccountRequest(
        @NotNull UUID challengeId,
        @NotBlank String code
) {}

public record RegisterResponse(String message) {}
```

La longitud mínima de contraseña es una política del ejemplo: el proyecto debe decidirla y explicarla. Nunca devuelvas el código de activación en la respuesta HTTP del registro. El destinatario debe obtenerlo desde su correo.

#### 8.4.3 Entidad del desafío de activación

Separa el desafío de activación de los campos del usuario. Así se puede guardar caducidad, consumo y el hash sin exponerlos en la respuesta de usuario:

```java
@Entity
@Table(name = "account_activation_challenges")
public class AccountActivationChallengeEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(nullable = false, length = 100)
    private String codeHash;

    @Column(nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    private boolean consumed;

    protected AccountActivationChallengeEntity() {}

    public AccountActivationChallengeEntity(
            UUID id,
            UserEntity user,
            String codeHash,
            Instant expiresAt
    ) {
        this.id = id;
        this.user = user;
        this.codeHash = codeHash;
        this.expiresAt = expiresAt;
        this.consumed = false;
    }

    public boolean isExpired(Instant now) {
        return !expiresAt.isAfter(now);
    }

    public boolean isConsumed() { return consumed; }
    public String getCodeHash() { return codeHash; }
    public UserEntity getUser() { return user; }
    public UUID getId() { return id; }

    public void consume() {
        consumed = true;
    }
}
```

Repositorio:

```java
public interface AccountActivationChallengeRepository
        extends JpaRepository<AccountActivationChallengeEntity, UUID> {
}
```

La columna `activado` de `UserEntity` debe tener valor inicial `false` y ser no nula. Si prefieres usar `Boolean`, comprueba explícitamente `Boolean.TRUE.equals(user.getActivado())`, porque `null` no equivale a `false`.

#### 8.4.4 Generar un token temporal seguro

Para activar una cuenta desde un enlace, no uses un PIN de seis cifras con una validez de 24 horas: se podría adivinar con suficientes intentos. Genera un token aleatorio largo (al menos 32 bytes) y legible en una URL:

```java
private final SecureRandom secureRandom = new SecureRandom();

private String generarCodigoActivacion() {
    byte[] bytes = new byte[32];
    secureRandom.nextBytes(bytes);
    return Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(bytes);
}
```

El token codificado tiene suficiente aleatoriedad y es válido para incluirlo en un enlace. El UUID `challengeId` identifica qué registro consultar; no es secreto. El token sí es secreto y se compara con el hash guardado mediante `passwordEncoder.matches(code, challenge.getCodeHash())`.

#### 8.4.5 Registro de usuario

Ejemplo de secuencia en `AuthService`; adapta las búsquedas y constructores a `UserEntity`:

```java
public RegisterResponse registrar(RegisterRequest request) {
    if (userRepository.existsByName(request.username())) {
        throw new UsernameAlreadyExistsException();
    }
    if (userRepository.existsByEmail(request.email())) {
        throw new EmailAlreadyRegisteredException();
    }

    UserEntity user = new UserEntity();
    user.setName(request.username());
    user.setEmail(request.email());
    user.setNombre(request.nombre());
    user.setPassword(passwordEncoder.encode(request.password()));
    user.setActivado(false);
    userRepository.save(user);

    String code = generarCodigoActivacion();
    UUID challengeId = UUID.randomUUID();
    AccountActivationChallengeEntity challenge =
            new AccountActivationChallengeEntity(
                    challengeId,
                    user,
                    passwordEncoder.encode(code),
                    Instant.now().plus(activationCodeTtl)
            );
    activationChallengeRepository.save(challenge);

    emailService.enviarCodigoActivacion(
            user.getEmail(),
            user.getNombre(),
            challengeId,
            code,
            activationCodeTtl
    );

    return new RegisterResponse(
            "Registro recibido. Revisa el correo para activar la cuenta."
    );
}
```

El fragmento enseña el orden lógico, pero hay una consideración importante: la base de datos y el servidor SMTP no comparten una transacción. Si el correo falla después de guardar el usuario, este queda pendiente de activación. En un proyecto didáctico, conserva ese estado y ofrece un endpoint de reenvío con límite de frecuencia; informa del fallo sin fingir que el correo se envió. En sistemas grandes se suele usar un patrón outbox para guardar la orden de envío de forma transaccional y procesarla en segundo plano.

No uses únicamente `existsByName` como garantía de unicidad: dos peticiones simultáneas podrían pasar esa comprobación. Añade restricciones únicas a las columnas `name` y `email` en la base de datos y convierte la violación de unicidad en una respuesta controlada. Las respuestas de registro también deberían evitar revelar información innecesaria sobre cuentas ya existentes.

El controlador de registro solo valida el JSON y delega:

```java
@PostMapping("/register")
public ResponseEntity<RegisterResponse> register(
        @Valid @RequestBody RegisterRequest request
) {
    RegisterResponse response = authService.registrar(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
}
```

El endpoint es público porque la persona todavía no tiene cuenta activa. Aun así, debe tener límites de frecuencia para evitar abuso y envío masivo de correo.

#### 8.4.6 Enviar el correo de activación

Añade un método específico en `EmailService`:

```java
public void enviarCodigoActivacion(
        String destinatario,
        String nombre,
        UUID challengeId,
        String code,
        Duration ttl
) {
    String activationUrl = UriComponentsBuilder
            .fromUriString("http://localhost:8080/activar-cuenta")
            .queryParam("challengeId", challengeId)
            .queryParam("code", code)
            .build()
            .encode()
            .toUriString();

    SimpleMailMessage mensaje = new SimpleMailMessage();
    mensaje.setTo(destinatario);
    mensaje.setSubject("Activa tu cuenta");
    mensaje.setText("""
            Hola %s:

            Para activar tu cuenta, abre este enlace:
            %s

            El enlace caduca en %s. Si no has solicitado la cuenta,
            ignora este correo.
            """.formatted(nombre, activationUrl, ttl));
    mailSender.send(mensaje);
}
```

Imports adicionales: `java.time.Duration`, `java.util.UUID` y `org.springframework.web.util.UriComponentsBuilder`.

En producción, la URL base no debe estar escrita en el código: configúrala como `app.public-base-url` por perfil/entorno, exige HTTPS y no incluyas el token en logs, analítica o referers. Una alternativa es mostrar el token al usuario para que lo copie en un formulario de activación.

#### 8.4.7 Activar la cuenta con POST

No hagas que un `GET /activar?code=...` cambie el estado de la cuenta. Clientes de correo y sistemas antivirus pueden abrir enlaces automáticamente para inspeccionarlos. El GET debe mostrar una página; esa página envía un POST explícito con el código:

```java
@PostMapping("/activate")
public ResponseEntity<Map<String, String>> activate(
        @Valid @RequestBody ActivateAccountRequest request
) {
    authService.activarCuenta(request.challengeId(), request.code());
    return ResponseEntity.ok(Map.of(
            "message", "Cuenta activada. Ya puedes iniciar sesión."
    ));
}
```

La lógica de `activarCuenta` debe:

1. Buscar el desafío por `challengeId`.
2. Rechazar si no existe, ya se consumió o expiró.
3. Comparar el código recibido con `codeHash` usando `PasswordEncoder.matches`.
4. Marcar el desafío como consumido.
5. Marcar el usuario asociado como activado.
6. Guardar ambos cambios en una sola transacción.

Haz que la operación sea atómica, por ejemplo usando `@Transactional` en el servicio. Nunca aceptes un `userId` en la petición para elegir qué usuario activar: el desafío ya está vinculado al usuario correcto.

#### 8.4.8 No permitir login antes de activar

En `iniciarLogin`, después de comprobar que usuario y contraseña coinciden, verifica el estado de activación antes de enviar el código de acceso:

```java
if (!Boolean.TRUE.equals(user.getActivado())) {
    throw new AccountNotActivatedException();
}
```

No crees una sesión autenticada ni un desafío de segundo factor para una cuenta no activada. Decide con el manejador de errores qué mensaje devolver; si quieres reducir la enumeración de cuentas, mantén mensajes públicos genéricos y ofrece el reenvío del email mediante un flujo limitado.

#### 8.4.9 Reenvío y vencimiento

Cuando el código expire, la cuenta sigue existiendo pero continúa desactivada. Ofrece `POST /api/auth/resend-activation` para generar un desafío nuevo, invalidar los anteriores y reenviar el mensaje. Protege ese endpoint con rate limiting y no confirmes a desconocidos si una dirección está registrada.

También se pueden eliminar desafíos expirados con una tarea programada. La limpieza libera datos antiguos; **no sustituye** la comprobación de expiración en `activarCuenta`.

---

## 9. Implementar el primer paso del login

La lógica debería estar en un servicio de autenticación, no repartida entre el controlador y el interceptor.

### 9.1 Generar código de forma segura

Para un código decimal de seis cifras, usa `SecureRandom`, no `Random`:

```java
private final SecureRandom secureRandom = new SecureRandom();

private String generarCodigo() {
    return "%06d".formatted(secureRandom.nextInt(1_000_000));
}
```

`%06d` conserva los ceros iniciales, por ejemplo `004271`.

Un código de seis cifras tiene un espacio reducido de posibilidades. Por eso también son obligatorios la caducidad corta, un límite de intentos y una limitación de frecuencia. No basta con esconder o hashear el código.

### 9.2 Servicio de autenticación, primer paso

El siguiente pseudocódigo muestra la secuencia completa; adapta nombres y constructores a tus entidades:

```java
public LoginStepResponse iniciarLogin(
        String username,
        String rawPassword,
        HttpSession session
) {
    // Un login nuevo no debe conservar una autenticación anterior en la misma sesión.
    session.removeAttribute("usuarioId");
    session.removeAttribute("pendingLoginChallengeId");

    UserEntity user = userRepository.findByName(username)
            .orElseThrow(this::credencialesInvalidas);

    if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
        throw credencialesInvalidas();
    }

    if (!Boolean.TRUE.equals(user.getActivado())) {
        throw new AccountNotActivatedException();
    }

    String code = generarCodigo();
    UUID challengeId = UUID.randomUUID();

    LoginChallengeEntity challenge = new LoginChallengeEntity(
            challengeId,
            user,
            passwordEncoder.encode(code),
            Instant.now().plus(Duration.ofMinutes(10))
    );
    challengeRepository.save(challenge);

    try {
        emailService.enviarCodigoAcceso(user.getEmail(), code);
    } catch (MailException ex) {
        challengeRepository.delete(challenge);
        throw new EmailDeliveryException("No se pudo enviar el código de acceso", ex);
    }

    session.removeAttribute("pendingLoginChallengeId");
    session.setAttribute("pendingLoginChallengeId", challengeId.toString());

    return new LoginStepResponse(
            true,
            "Si los datos son correctos, recibirás un código de acceso por email."
    );
}
```

Consideraciones del ejemplo:

- La respuesta no crea todavía `usuarioId` en la sesión.
- El identificador del desafío se asocia a la sesión temporal. En el siguiente paso no se confía en un ID de usuario enviado por el cliente.
- `PasswordEncoder.encode(code)` permite no almacenar el código en claro. Limitar los intentos sigue siendo imprescindible.
- Si falla el envío, no se debe dejar al cliente con una respuesta de éxito. La gestión definitiva de transacciones y correo se debe diseñar con cuidado: una transacción de base de datos no puede deshacer un correo ya enviado.
- En una aplicación desplegada en varios servidores, guarda los desafíos en una base de datos compartida o un almacén compartido. No dependas de variables estáticas o de la memoria de una instancia.

Para evitar enumeración de usuarios, en una versión más rigurosa la API devuelve un mensaje genérico incluso cuando el usuario no existe. En ese caso hay que diseñar también cómo evitar diferencias de tiempo y cómo responder a fallos SMTP sin filtrar información.

### 9.3 Controlador del primer paso

```java
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginStepResponse login(
            @Valid @RequestBody LoginRequest request,
            HttpSession session
    ) {
        return authService.iniciarLogin(
                request.username(),
                request.password(),
                session
        );
    }
}
```

`@RequestBody` convierte el JSON en el DTO. `@Valid` activa las restricciones. El controlador se limita a recibir, delegar y responder.

---

## 10. Verificar el código y crear la sesión real

### 10.1 Reglas de verificación

Al recibir el código, comprueba en este orden:

1. Hay un `pendingLoginChallengeId` en la sesión.
2. El desafío existe.
3. No está consumido.
4. No ha caducado.
5. No se ha superado el límite de intentos.
6. `PasswordEncoder.matches(codigoIntroducido, hashGuardado)` es verdadero.
7. Se consume el desafío.
8. Se elimina el identificador de desafío pendiente.
9. Se cambia el ID de sesión y se marca la sesión como autenticada.

El código debe servir una sola vez. Si se permite reutilizarlo hasta que caduque, una persona que lo haya obtenido podría volver a autenticarse.

### 10.2 Servicio de verificación

El servicio devuelve un resultado en vez de lanzar una excepción después de incrementar el contador. Así el cambio del número de intentos puede confirmarse en la base de datos. El cambio de sesión se hace después de que termine esta operación transaccional:

```java
public record EmailCodeVerification(boolean verified, Long usuarioId) {
    static EmailCodeVerification invalid() {
        return new EmailCodeVerification(false, null);
    }

    static EmailCodeVerification valid(Long usuarioId) {
        return new EmailCodeVerification(true, usuarioId);
    }
}

@Transactional
public EmailCodeVerification verificarCodigo(
        String rawCode,
        String challengeIdValue
) {
    if (challengeIdValue == null) {
        return EmailCodeVerification.invalid();
    }

    UUID challengeId;
    try {
        challengeId = UUID.fromString(challengeIdValue);
    } catch (IllegalArgumentException ex) {
        return EmailCodeVerification.invalid();
    }

    Optional<LoginChallengeEntity> challengeOpt =
            challengeRepository.findById(challengeId);
    if (challengeOpt.isEmpty()) {
        return EmailCodeVerification.invalid();
    }
    LoginChallengeEntity challenge = challengeOpt.get();

    Instant now = Instant.now();
    if (challenge.isConsumed()
            || challenge.isExpired(now)
            || challenge.getFailedAttempts() >= 5) {
        return EmailCodeVerification.invalid();
    }

    if (!passwordEncoder.matches(rawCode, challenge.getCodeHash())) {
        challenge.registerFailedAttempt();
        return EmailCodeVerification.invalid();
    }

    challenge.consume();
    return EmailCodeVerification.valid(challenge.getUser().getId());
}
```

Este fragmento necesita pequeñas decisiones de implementación:

- Protege el desafío frente a dos verificaciones simultáneas. En aplicaciones importantes se puede bloquear la fila durante la consulta (`PESSIMISTIC_WRITE`) o consumirla mediante una actualización condicional.
- Si `changeSessionId()` no está disponible en la versión Servlet utilizada, invalida la sesión temporal y crea una nueva sesión, asegurándote de no perder datos que necesites.
- No guardes en sesión un `UserEntity`, un `Optional<UserEntity>` ni la contraseña. Guarda un principal mínimo, por ejemplo un ID.
- Añade límite de solicitudes para pedir códigos y límite de intentos tanto por desafío como por cuenta/IP. Un límite de cinco intentos por desafío es un punto de partida didáctico, no una política universal.

### 10.3 Endpoint de verificación

```java
@PostMapping("/verify-email-code")
public ResponseEntity<Map<String, String>> verifyEmailCode(
        @Valid @RequestBody VerifyEmailCodeRequest request,
        HttpServletRequest servletRequest
) {
    HttpSession session = servletRequest.getSession(false);
    String challengeId = session == null
            ? null
            : (String) session.getAttribute("pendingLoginChallengeId");

    EmailCodeVerification result =
            authService.verificarCodigo(request.code(), challengeId);
    if (!result.verified()) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Código no válido o expirado"));
    }

    session.removeAttribute("pendingLoginChallengeId");
    servletRequest.changeSessionId();
    session.setAttribute("usuarioId", result.usuarioId());

    return ResponseEntity.ok(Map.of(
            "message", "Autenticación completada"
    ));
}
```

El cliente debe enviar y conservar la cookie de sesión que recibe el servidor. La respuesta no necesita devolver un token en el JSON porque este ejemplo usa autenticación con sesión/cookie.

### 10.4 Logout

```java
@PostMapping("/logout")
public ResponseEntity<Void> logout(HttpServletRequest request) {
    HttpSession session = request.getSession(false);
    if (session != null) {
        session.invalidate();
    }
    return ResponseEntity.noContent().build();
}
```

El logout invalida la sesión en el servidor. El cliente también debe dejar de enviar la cookie antigua.

---

## 11. Proteger solo POST y PUT con `@RequiredAuth`

### 11.1 Anotación

El proyecto de ejemplo ya tiene una anotación similar. Una versión mínima:

```java
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequiresAuth {}
```

Se permite ponerla sobre un método o sobre una clase. Si se aplica a una clase, protege todos sus métodos salvo que se diseñe expresamente una excepción. Para este ejercicio es más claro anotarla únicamente en POST y PUT.

### 11.2 Interceptor

Un interceptor puede comprobar la anotación antes de que Spring ejecute el método del controlador:

```java
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler
    ) throws IOException {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        boolean requiresAuth =
                handlerMethod.hasMethodAnnotation(RequiresAuth.class)
                || AnnotatedElementUtils.findMergedAnnotation(
                        handlerMethod.getBeanType(),
                        RequiresAuth.class
                ) != null;

        if (!requiresAuth) {
            return true;
        }

        HttpSession session = request.getSession(false);
        boolean authenticated = session != null
                && session.getAttribute("usuarioId") instanceof Long;

        if (!authenticated) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.getWriter().write(
                    "{\"message\":\"Debe iniciar sesión\"}"
            );
            return false;
        }

        return true;
    }
}
```

Imports relevantes:

```java
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
```

Explicación:

- Si el handler no es un método de controlador —por ejemplo, un recurso estático— el interceptor no inventa una identidad y deja que continúe el procesamiento normal.
- `getSession(false)` consulta si existe sesión sin crear una nueva para un usuario anónimo.
- Se exige un `usuarioId` del tipo esperado, no solo que exista cualquier atributo llamado `"usuario"`.
- Se comprueba la anotación tanto en el método como en la clase. Buscar solo la anotación del método ignora una anotación puesta en la clase.
- La respuesta no contiene detalles internos ni crea una sesión por el mero hecho de rechazar la petición.

En el código real, suele ser mejor generar errores usando un manejador común y un DTO de error, en lugar de construir JSON a mano. El fragmento está reducido para enseñar el comportamiento esencial.

### 11.3 Registrar el interceptor

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    public WebConfig(AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/recetas/**");
    }
}
```

El interceptor se ejecuta en las rutas de recetas, pero solo bloquea aquellas operaciones cuyo handler tenga `@RequiresAuth`. Así, los GET sin anotación siguen siendo públicos y los POST/PUT anotados requieren sesión.

No hace falta añadir `excludePathPatterns("/api/auth/**")` para que esos endpoints sean públicos si el interceptor solo se registra en `/api/recetas/**`.

---

## 12. Crear el servicio de recetas

El servicio aplica reglas de negocio y trabaja con entidades. Por ejemplo:

```java
@Service
public class RecetaService {

    private final RecetaRepository recetaRepository;
    private final UserRepository userRepository;

    public RecetaService(
            RecetaRepository recetaRepository,
            UserRepository userRepository
    ) {
        this.recetaRepository = recetaRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<RecetaResponse> listar() {
        return recetaRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RecetaResponse buscarPorId(Long id) {
        RecetaEntity receta = recetaRepository
                .findWithPasosAndIngredientesById(id)
                .orElseThrow(() -> new RecetaNotFoundException(id));
        return toResponse(receta);
    }

    @Transactional
    public RecetaResponse crear(RecetaRequest request, Long usuarioId) {
        UserEntity propietario = userRepository.findById(usuarioId)
                .orElseThrow(AuthenticatedUserNotFoundException::new);

        RecetaEntity receta = new RecetaEntity(
                request.titulo(),
                request.descripcion(),
                propietario
        );

        request.pasos().forEach(p -> receta.addPaso(
                new PasoEntity(p.numero(), p.instruccion())
        ));
        request.ingredientes().forEach(i -> receta.addIngrediente(
                new IngredienteEntity(i.nombre(), i.cantidad())
        ));
        receta.getEtiquetas().addAll(request.etiquetas());

        return toResponse(recetaRepository.save(receta));
    }

    @Transactional
    public RecetaResponse reemplazar(
            Long recetaId,
            RecetaRequest request,
            Long usuarioId
    ) {
        RecetaEntity receta = recetaRepository
                .findWithPasosAndIngredientesById(recetaId)
                .orElseThrow(() -> new RecetaNotFoundException(recetaId));

        if (!receta.getPropietario().getId().equals(usuarioId)) {
            throw new ForbiddenOperationException();
        }

        List<PasoEntity> pasos = request.pasos().stream()
                .map(p -> new PasoEntity(p.numero(), p.instruccion()))
                .toList();

        List<IngredienteEntity> ingredientes = request.ingredientes().stream()
                .map(i -> new IngredienteEntity(i.nombre(), i.cantidad()))
                .toList();

        receta.replaceContenido(
                request.titulo(),
                request.descripcion(),
                pasos,
                ingredientes,
                request.etiquetas()
        );

        return toResponse(receta);
    }

    private RecetaResponse toResponse(RecetaEntity receta) {
        return new RecetaResponse(
                receta.getId(),
                receta.getTitulo(),
                receta.getDescripcion(),
                receta.getIngredientes().stream()
                        .map(i -> new IngredienteResponse(
                                i.getNombre(), i.getCantidad()
                        ))
                        .toList(),
                receta.getPasos().stream()
                        .map(p -> new PasoResponse(
                                p.getNumero(), p.getInstruccion()
                        ))
                        .toList(),
                List.copyOf(receta.getEtiquetas())
        );
    }
}
```

Este código muestra las responsabilidades, pero debes añadir las excepciones propias (`RecetaNotFoundException`, `ForbiddenOperationException`, etc.) y traducirlas a HTTP en un `@RestControllerAdvice`.

Observa especialmente:

- Crear una receta obtiene al propietario mediante el ID autenticado, no desde el JSON.
- El GET solo transforma datos y no requiere una identidad.
- El PUT comprueba que la receta pertenece al usuario autenticado. Estar autenticado no significa tener permiso para modificar cualquier recurso.
- El PUT reemplaza todo el contenido de la receta. Si se quisiera modificar solo algunos campos, sería más apropiado definir un `PATCH` con semántica parcial.
- Las operaciones que cambian varias filas se ejecutan en una transacción.
- La entidad JPA se convierte a DTO antes de salir de la capa de servicio.

En `UserEntity` hace falta un getter para `id` o un método equivalente. Ajusta el ejemplo al estilo que ya use tu proyecto (Lombok, getters manuales o records de dominio).

---

## 13. Definir los endpoints REST

```java
@RestController
@RequestMapping("/api/recetas")
public class RecetaController {

    private final RecetaService recetaService;

    public RecetaController(RecetaService recetaService) {
        this.recetaService = recetaService;
    }

    // Público: no tiene @RequiresAuth.
    @GetMapping
    public List<RecetaResponse> listar() {
        return recetaService.listar();
    }

    // Público: no tiene @RequiresAuth.
    @GetMapping("/{id}")
    public RecetaResponse buscar(@PathVariable Long id) {
        return recetaService.buscarPorId(id);
    }

    // Protegido: el interceptor exige sesión.
    @RequiresAuth
    @PostMapping
    public ResponseEntity<RecetaResponse> crear(
            @Valid @RequestBody RecetaRequest request,
            HttpSession session
    ) {
        Long usuarioId = (Long) session.getAttribute("usuarioId");
        RecetaResponse creada = recetaService.crear(request, usuarioId);
        return ResponseEntity
                .created(URI.create("/api/recetas/" + creada.id()))
                .body(creada);
    }

    // Protegido: reemplaza el recurso identificado por la ruta.
    @RequiresAuth
    @PutMapping("/{id}")
    public RecetaResponse reemplazar(
            @PathVariable Long id,
            @Valid @RequestBody RecetaRequest request,
            HttpSession session
    ) {
        Long usuarioId = (Long) session.getAttribute("usuarioId");
        return recetaService.reemplazar(id, request, usuarioId);
    }
}
```

Buenas prácticas REST que se ven aquí:

- El ID de un recurso forma parte de la ruta (`/recetas/{id}`), no se pasa como parámetro de consulta para un PUT.
- POST crea un recurso y devuelve `201 Created`, junto con su ubicación y representación.
- PUT reemplaza el recurso de esa ruta y devuelve el recurso actualizado.
- GET es seguro: leer no cambia datos.
- El controlador no duplica el guardado ni llama a dos servicios que repiten la misma operación.

### 13.1 Extraer el usuario de sesión sin casts inseguros

El interceptor ya ha comprobado que existe `usuarioId`. Aun así, para mantener el código seguro, se puede centralizar esa lectura:

```java
private Long requireUsuarioId(HttpSession session) {
    Object value = session.getAttribute("usuarioId");
    if (value instanceof Long usuarioId) {
        return usuarioId;
    }
    throw new UnauthenticatedException();
}
```

En una aplicación real se puede tener un objeto de principal o utilizar el contexto de seguridad de Spring Security. No guardes el resultado de `findById` como un `Optional` en la sesión; guarda un valor pequeño y estable.

---

## 14. Traducir errores a respuestas HTTP

Una API debe distinguir errores conocidos:

| Situación | HTTP esperado |
|---|---:|
| JSON mal formado o validación fallida | `400 Bad Request` |
| No hay sesión al llamar a POST/PUT | `401 Unauthorized` |
| Hay sesión, pero el recurso pertenece a otro usuario | `403 Forbidden` o `404 Not Found`, según la política |
| ID de receta inexistente | `404 Not Found` |
| Error inesperado del servidor | `500 Internal Server Error` |

Un `@RestControllerAdvice` puede convertir excepciones de aplicación en respuestas JSON. Evita capturar cualquier excepción y devolver `200 OK`, y no envíes stack traces ni detalles de base de datos al cliente.

Ejemplo simplificado:

```java
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(RecetaNotFoundException.class)
    ResponseEntity<Map<String, String>> notFound(RecetaNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", "Receta no encontrada"));
    }

    @ExceptionHandler(ForbiddenOperationException.class)
    ResponseEntity<Map<String, String>> forbidden() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("message", "No tienes permiso para modificar esta receta"));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String, Object>> invalidBody(
            MethodArgumentNotValidException ex
    ) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );
        return ResponseEntity.badRequest().body(Map.of(
                "message", "Los datos enviados no son válidos",
                "errors", errors
        ));
    }
}
```

La clase de error de una petición anónima puede devolver `401` desde el interceptor, o delegar en una capa común. Usa el mismo formato de error en toda la API.

---

## 15. Probar el flujo manualmente

### 15.1 Configurar el cliente HTTP

Se puede usar el cliente `.http` del IDE, Postman o Insomnia. El cliente debe conservar las cookies entre las solicitudes. Si el cliente no mantiene cookies, la verificación y el POST no verán la misma sesión temporal/autenticada.

### 15.2 Login: contraseña correcta

```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "username": "usuario-demo",
  "password": "contraseña-demo"
}
```

Respuesta esperada:

```json
{
  "requiresEmailCode": true,
  "message": "Si los datos son correctos, recibirás un código de acceso por email."
}
```

Abre MailHog y copia el código. Comprueba que aún no se ha creado una sesión autenticada antes de verificarlo.

### 15.3 Verificar el código

```http
POST http://localhost:8080/api/auth/verify-email-code
Content-Type: application/json

{
  "code": "042781"
}
```

El cliente debe conservar la cookie de sesión que envía el servidor. Tras una respuesta de éxito, esa cookie representa una sesión autenticada.

### 15.4 GET público, sin hacer login

Abre una sesión privada del cliente o borra las cookies y prueba:

```http
GET http://localhost:8080/api/recetas
```

Debe responder aunque no se haya hecho login.

### 15.5 POST protegido, sin hacer login

Sin cookie de sesión autenticada:

```http
POST http://localhost:8080/api/recetas
Content-Type: application/json

{
  "titulo": "Tortilla de patata",
  "descripcion": "Para cuatro personas",
  "ingredientes": [
    { "nombre": "Patatas", "cantidad": "600 g" },
    { "nombre": "Huevos", "cantidad": "6 unidades" }
  ],
  "pasos": [
    { "numero": 1, "instruccion": "Cortar las patatas." },
    { "numero": 2, "instruccion": "Cocinarlas y mezclarlas con el huevo." }
  ],
  "etiquetas": ["tradicional"]
}
```

Debe responder `401 Unauthorized`, sin crear la receta.

### 15.6 POST después de completar login

Repite el mismo POST conservando la cookie obtenida después de verificar el email. Debe responder `201 Created` y devolver una receta con ID y listas anidadas.

### 15.7 PUT protegido

```http
PUT http://localhost:8080/api/recetas/17
Content-Type: application/json

{
  "titulo": "Tortilla mejorada",
  "descripcion": "Actualización de la receta completa",
  "ingredientes": [
    { "nombre": "Patatas", "cantidad": "700 g" },
    { "nombre": "Huevos", "cantidad": "6 unidades" }
  ],
  "pasos": [
    { "numero": 1, "instruccion": "Preparar los ingredientes." }
  ],
  "etiquetas": ["tradicional", "actualizada"]
}
```

Verifica tres casos: sin sesión devuelve 401; con sesión de otro usuario no modifica la receta; con sesión del propietario la reemplaza.

---

## 16. Pruebas automatizadas que deberías escribir

El test que solo arranca el contexto es útil, pero no demuestra que la autorización funcione. Añade pruebas de comportamiento:

1. GET de recetas responde `200` sin login.
2. GET de una receta inexistente responde `404`.
3. POST sin sesión responde `401` y no crea datos.
4. PUT sin sesión responde `401`.
5. Login con contraseña incorrecta no inicia sesión autenticada.
6. Login correcto pide el código y todavía no permite POST.
7. Código incorrecto se rechaza y aumenta los intentos.
8. Código expirado se rechaza.
9. Un código válido autentica y no se puede volver a usar.
10. Registro crea la cuenta desactivada y envía un código cuyo hash se persiste.
11. Código de activación incorrecto, expirado o ya usado no activa la cuenta.
12. Código de activación válido activa la cuenta una sola vez.
13. Una cuenta no activada no puede completar login ni pedir el código de acceso.
14. POST autenticado guarda los ingredientes y pasos.
15. PUT autenticado actualiza la lista anidada.
16. Un usuario no puede modificar la receta de otro.
17. Una petición con ingrediente vacío falla con `400`.

Para pruebas web de controlador suele utilizarse MockMvc y un servicio de correo simulado. No envíes correos reales en los tests. Comprueba también el contenido de la base de datos después de cada operación, no solo el status HTTP.

---

## 17. Errores habituales y por qué están mal

### Guardar dos veces en un POST

Si el controlador llama a dos servicios que ambos ejecutan `repository.save`, una sola solicitud puede crear dos filas. El flujo debe tener un único camino de guardado:

```text
HTTP -> Controller -> Service -> Repository -> Database
```

### Usar `Optional.get()` sin comprobar

`optional.get()` lanza una excepción si no hay valor. Traduce la ausencia a un error controlado, normalmente `404`, en vez de provocar un `500`.

### Aceptar el propietario desde el JSON

El cliente puede cambiar `"usuarioId": 1` por otro ID. La identidad debe venir de la sesión autenticada. El servidor debe comprobar además la propiedad del recurso durante el PUT.

### Devolver entidades directamente

Una entidad puede contener campos internos o relaciones lazy. Devuelve DTOs diseñados para la API.

### Guardar contraseña o código en claro

Las contraseñas nunca se guardan en texto plano. Los códigos de email también se guardan preferiblemente como hash, tienen una expiración corta y se limitan sus intentos.

### Crear sesión durante una petición anónima

`request.getSession()` crea una sesión si no existe. Para comprobar si alguien ya tiene sesión, usa `getSession(false)`.

### Comprobar solo la anotación del método

Si `@RequiresAuth` está puesta sobre la clase y el interceptor solo busca anotaciones de métodos, no se aplicará. Debe definirse y probarse una política clara para ambos lugares.

### Confiar en que un interceptor protege toda la aplicación

Un interceptor solo se aplica a las rutas registradas y al flujo MVC. Comprueba `addPathPatterns`, exclusiones y endpoints alternativos. Spring Security ofrece una infraestructura más completa para reglas de autorización.

### Responder éxito cuando falla el correo

Si se captura la excepción del mailer y se continúa como si se hubiese enviado, el usuario no puede completar el flujo y el sistema oculta el fallo real. Maneja el error explícitamente y no imprimas códigos reales para “solucionarlo”.

---

## 18. Seguridad y decisiones para producción

El ejemplo sirve para aprender, pero no debe exponerse directamente en Internet sin endurecerlo:

- **HTTPS obligatorio.** Protege la contraseña, el código y la cookie en tránsito.
- **Cookies seguras.** Configura `HttpOnly`, `Secure` y `SameSite` según el flujo de la aplicación.
- **CSRF.** La autenticación con cookies de sesión necesita protección frente a solicitudes falsificadas desde otros sitios. No desactives CSRF sin entender el riesgo y el diseño del cliente.
- **Límites de frecuencia.** Limita solicitudes de login y de envío de código por cuenta, IP y periodo.
- **Intentos limitados.** Caduca o bloquea un desafío tras varios códigos incorrectos.
- **Caducidad y uso único.** Los códigos expiran pronto y se consumen al validar.
- **Respuestas no enumerables.** No reveles si una cuenta existe mediante mensajes distintos.
- **Sin secretos en logs.** Nunca registres contraseñas, códigos, cookies o tokens.
- **Gestión de credenciales.** SMTP y claves se obtienen del entorno o de un gestor de secretos.
- **Sesiones compartidas.** En varias instancias, usa un almacenamiento compartido de sesiones/desafíos.
- **Auditoría prudente.** Registra eventos relevantes sin guardar códigos ni datos secretos.
- **Correo no es infalible.** Si un atacante controla el correo del usuario, controla este segundo factor. Email OTP mejora el flujo didáctico, pero no es el método de segundo factor más fuerte.
- **Framework de seguridad.** Para producción, prefiere Spring Security para autenticación, autorización, gestión de sesiones y CSRF. Un interceptor personalizado es una herramienta didáctica y fácil de configurar mal.

---

## 19. Orden recomendado para implementarlo sin perderse

Haz una pequeña parte, ejecútala y entiéndela antes de avanzar:

1. Comprueba que el proyecto compila y arranca.
2. Crea `RecetaRequest`, los DTO anidados y `RecetaResponse`.
3. Crea las entidades JPA de receta, paso e ingrediente.
4. Crea el repositorio y prueba un GET público con datos de desarrollo.
5. Implementa el servicio de recetas y el mapeo entidad-DTO.
6. Añade POST y PUT sin autenticación temporalmente, prueba el JSON anidado y valida las listas.
7. Configura MailHog y la duración de activación; crea usuario, desafío y flujo de registro/activación.
8. Comprueba que un usuario no activado no puede iniciar sesión.
9. Implementa hash de contraseña y login del primer paso.
10. Añade el código temporal de acceso, su caducidad, intentos y endpoint de verificación.
11. Crea la sesión solo después de verificar el código de acceso.
12. Implementa `@RequiresAuth` y el interceptor.
13. Protege únicamente POST y PUT; deja los GET públicos.
14. Añade comprobación de propietario en el servicio de actualización.
15. Escribe pruebas automatizadas para activación, acceso, errores, expiración y listas.
16. Revisa errores, logs, cookies y configuración antes de pensar en desplegarlo.

La idea es no añadir todas las capas a la vez. Si el POST devuelve mal las listas, se puede comprobar el DTO, el mapeo y JPA antes de investigar autenticación. Si el POST devuelve 401, se revisa el login, la cookie y el interceptor separadamente.

---

## 20. Resumen mental del sistema

Cuando recibas una petición, sigue el recorrido:

```text
Cliente HTTP
  -> Controller (ruta, método HTTP, DTO y status)
  -> Interceptor (solo operaciones anotadas requieren sesión)
  -> Service (reglas, usuario autenticado, permisos y transacción)
  -> Repository (consultas y persistencia)
  -> Base de datos
```

Para login:

```text
registro -> enlace/código de activación -> cuenta activada
username + password
  -> comprobar hash
  -> comprobar cuenta activada
  -> generar desafío y enviar código
  -> verificar código, caducidad e intentos
  -> crear sesión autenticada
  -> cookie de sesión en las siguientes peticiones
```

Y para el recurso:

```text
GET público -> devuelve RecetaResponse con listas anidadas
POST protegido -> crea una receta cuyo dueño se obtiene de la sesión
PUT protegido -> actualiza la receta solo si pertenece al usuario
```

Si puedes explicar qué información viaja en el JSON, qué información se guarda en la base de datos, qué representa la cookie y qué capa toma cada decisión, ya no estás copiando anotaciones: estás entendiendo el diseño.
