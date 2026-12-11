Actúa como un desarrollador Java senior experto en JPA e Hibernate. Necesito migrar este proyecto existente de JDBC a **JPA (Jakarta/Javax Persistence API) usando Hibernate como proveedor**, manteniendo la arquitectura por capas (UI/Text Client -> Service -> DAO/Repository -> Model/Entities) y la gestión de excepciones actual.

### 1. Configuración de JPA y Dependencias
- Actualiza el `pom.xml` para incluir las dependencias necesarias de Hibernate/JPA y el driver de la base de datos.
- Crea el archivo de configuración `src/main/resources/META-INF/persistence.xml` con la unidad de persistencia apuntando a la base de datos del Hospital.
- Crea una clase de utilidad `JPAUtil` (siguiendo el patrón Singleton) que gestione el `EntityManagerFactory` a partir de `persistence.xml` y proporcione instancias de `EntityManager` (`getEntityManager()`), cerrando los recursos adecuadamente.
- Elimina las antiguas clases de conexión JDBC (`DBConnection`, `HikariCP`, etc.) que ya no sean necesarias.

### 2. Mapeo de Entidades (Modelos)
Convierte los modelos actuales en entidades JPA (`@Entity`, `@Table`, `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`, `@Column`) respetando la estructura de tablas existente en la base de datos y las siguientes relaciones:
- **Patient**: `id`, `name`, `dob` (`LocalDate`), etc. Relación `@OneToOne(mappedBy = "patient")` con `Credential` (y cascada apropiada al persistir/eliminar si aplica).
- **Credential**: `id`, `username`, `password`. Relación `@OneToOne(fetch = FetchType.LAZY)` con `@JoinColumn(name = "patient_id")` hacia `Patient` (lado propietario de la relación).
- **MedRecord** (`MedRecords`): `id`, `date`, relación `@ManyToOne` con `@JoinColumn` hacia `Patient`, y relación `@OneToMany(mappedBy = "medRecord")` con `List<PrescribedMedication>` (o `Medication`).
- **PrescribedMedication** (`PrescribedMedications`): `id`, `name`, etc., y relación `@ManyToOne` con `@JoinColumn` hacia `MedRecord`.
- **Payment** (`Payments`): `id`, etc., y relación `@ManyToOne` con `@JoinColumn` hacia `Patient`.
- **Appointment** (`Appointments`): `id`, etc., y relación `@ManyToOne` con `@JoinColumn` hacia `Patient`.
- *(Si existe la entidad Doctor para la opción 5 del menú, mapéala también correctamente como `@Entity`).*

### 3. Refactorización de la Capa DAO / Repositorio
Reemplaza todas las consultas SQL nativas y el uso de `Connection`, `PreparedStatement` y `ResultSet` por operaciones estándar de **JPA (`EntityManager`) y JPQL**:
- **Lecturas**: Usa `em.find(Clase.class, id)` para búsquedas por ID y `em.createQuery("SELECT e FROM Entidad e ...", Entidad.class).getResultList()` (o `.getSingleResult()` con parámetros nombrados `:param`) para listados y filtros.
- **Escrituras (Add, Update, Delete)**: Gestiona explícitamente las transacciones con `EntityTransaction tx = em.getTransaction()`:
  - Inicia con `tx.begin()`, ejecuta `em.persist()`, `em.merge()` o `em.remove()` (asegurándote de que la entidad esté en estado *Persistent* antes de borrarla), y confirma con `tx.commit()`.
  - En el bloque `catch`, haz `if (tx != null && tx.isActive()) tx.rollback();` y relanza la excepción personalizada del proyecto.
  - Cierra siempre el `EntityManager` en el bloque `finally` o mediante gestión controlada.
- **Importante**: Usa exclusivamente la API estándar de JPA (`EntityManager`, `EntityTransaction`, `TypedQuery`, JPQL), **no** uses la API nativa de Hibernate (`Session`, `SessionFactory` o `hibernate.cfg.xml`).

### 4. Funcionalidades Requeridas en la Interfaz de Texto (Main)
Asegúrate de que el flujo de consola funcione de extremo a extremo con JPA para todos los puntos del menú:
- **Login**: Validar `username` y `password` consultando la entidad `Credential` mediante JPQL antes de mostrar el menú principal.
- **1. Get all Patients**
- **2. Add Patient** (asegurando que se guarde correctamente junto a su `Credential` vinculada bidireccionalmente)
- **3. Update Patient**
- **4. Delete Patient**
- **5. Get all Doctors**
- **6. Get all MedRecords by patient**
- **7. Add MedRecord** (incluyendo su lista de medicaciones prescritas si aplica)
- **8. Update MedRecord**
- **9. Delete MedRecord**
- **10. Exit** (cerrando el `EntityManagerFactory` de `JPAUtil`)

Analiza primero la estructura actual de paquetes, nombres exactos de tablas/columnas en el código JDBC actual y excepciones personalizadas para mantener total compatibilidad antes de aplicar los cambios.
```[cite: 3, 6, 8, 9, 10, 11, 13, 15, 16, 17, 26, 28, 30, 38, 49, 53]

### Consejos rápidos antes de lanzarlo en Copilot:
* **Etiqueta los archivos clave** en el chat de Copilot (usando `#` o arrastrándolos): pásale tu `pom.xml`, el archivo SQL de creación de tablas (si lo tienes) y tu carpeta `dao/` y `model/` para que Copilot copie los nombres exactos de las columnas (`@Column(name = "...")`) y no se los invente.
* **Revisa el paquete de JPA**: Fíjate si en tu `pom.xml` o JDK estás usando `javax.persistence.*` (como sale en tus diapositivas) o `jakarta.persistence.*` (Hibernate 6+), y díselo a Copilot en una línea al final si ya tienes una versión concreta de Hibernate decidida.