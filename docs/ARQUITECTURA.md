# Arquitectura de TaskFlow

Esta guía resume cómo está organizado TaskFlow y cómo se conectan sus partes. La aplicación es una API REST con Java 21 y Spring Boot; el punto de entrada `TaskflowApiApplication` (`src/main/java/com/taskflow/TaskflowApiApplication.java`) activa el escaneo de componentes desde `com.taskflow`, por lo que sus subpaquetes se registran como beans de Spring.

## Capas y paquetes

Los paquetes principales están bajo `src/main/java/com/taskflow/`:

| Paquete | Responsabilidad |
| --- | --- |
| `controller` | Adaptar HTTP a llamadas de aplicación. Los controladores reciben y devuelven DTOs, no exponen entidades JPA. |
| `dto` | Contratos de entrada y salida de la API. Las restricciones del request se validan en el límite HTTP. |
| `service` | Coordinar casos de uso, repositorios y búsquedas relacionadas; traducir algunos errores del dominio a errores de aplicación. |
| `model` | Entidades y reglas de negocio. Por ejemplo, `Task` (`src/main/java/com/taskflow/model/Task.java`) define las invariantes y el cambio de estado. |
| `mapper` | Conversión explícita entre DTOs y modelos. `TaskMapper` (`src/main/java/com/taskflow/mapper/TaskMapper.java`) separa creación de rehidratación. |
| `repository` | Interfaces de persistencia basadas en Spring Data JPA, como `TaskRepository` (`src/main/java/com/taskflow/repository/TaskRepository.java`). |
| `exception` y `advice` | Excepciones tipadas y su traducción centralizada a respuestas HTTP mediante `GlobalExceptionHandler` (`src/main/java/com/taskflow/advice/GlobalExceptionHandler.java`). |
| `config` y `security` | Configuración transversal de Spring Security, autenticación JWT y autorización dependiente de datos. |

El diseño mantiene las dependencias en una dirección práctica: el controlador delega en servicios; los servicios usan repositorios y mappers; el modelo conserva las reglas que deben cumplirse aunque cambie la forma de invocar el caso de uso.

## Recorrido de `POST /projects/{projectId}/tasks`

1. `TaskController.createTask` (`src/main/java/com/taskflow/controller/TaskController.java`) recibe el `projectId` de la ruta y un `TaskRequest` (`src/main/java/com/taskflow/dto/TaskRequest.java`). `@Valid` activa la validación declarada en el DTO antes de ejecutar el método; si falla, la solicitud se convierte en un error HTTP por el manejador global.
2. El controlador comprueba que el proyecto existe con `ProjectService.buscarPorId` (`src/main/java/com/taskflow/service/ProjectService.java`). Si no existe, lanza `ProjectNotFoundException` (`src/main/java/com/taskflow/exception/ProjectNotFoundException.java`), que se responde como 404. El `projectId` usado para crear la tarea proviene de la ruta, no del cuerpo.
3. El controlador delega en `TaskService.crear` (`src/main/java/com/taskflow/service/TaskService.java`), que convierte el request con `TaskMapper.aEntidadNueva` (`src/main/java/com/taskflow/mapper/TaskMapper.java`) y guarda la entidad con `TaskRepository.save` (`src/main/java/com/taskflow/repository/TaskRepository.java`). El mapper usa la fábrica `Task.crear` (`src/main/java/com/taskflow/model/Task.java`), que fija el estado inicial en `TODO`, deja que la base de datos asigne el ID y aplica las invariantes del dominio.
4. `TaskController` convierte la tarea guardada en `TaskResponse` (`src/main/java/com/taskflow/dto/TaskResponse.java`) con `TaskMapper.aResponse` (`src/main/java/com/taskflow/mapper/TaskMapper.java`) y responde `201 Created` con un encabezado `Location` que apunta a `/tasks/{id}`.

Las excepciones de validación de dominio se traducen en `GlobalExceptionHandler` a respuestas 400. La ausencia del proyecto se distingue como 404; no se guarda ninguna tarea si el proyecto no existe o si falla una validación.

## Dónde viven las reglas de negocio

Las reglas propias de una tarea viven en `Task` (`src/main/java/com/taskflow/model/Task.java`), junto a sus datos: el título es obligatorio y debe medir entre 3 y 120 caracteres, toda tarea requiere un proyecto, y al crearla la fecha límite no puede estar en el pasado. La fábrica `Task.crear` establece el estado inicial `TODO`. Las transiciones de estado también pertenecen al modelo; por ejemplo, no se permite pasar a `DONE` sin responsable.

`TaskService` (`src/main/java/com/taskflow/service/TaskService.java`) orquesta la operación y adapta errores cuando hace falta —por ejemplo, traduce una validación de transición a `TaskStateException` (`src/main/java/com/taskflow/exception/TaskStateException.java`)—, pero no duplica las invariantes. `TaskMapper` (`src/main/java/com/taskflow/mapper/TaskMapper.java`) usa la fábrica para una creación nueva y el constructor de rehidratación en un reemplazo `PUT`, pues editar una tarea existente no debe volver a aplicar la regla temporal de creación.

## Seguridad y JWT

`SecurityConfig` (`src/main/java/com/taskflow/config/SecurityConfig.java`) configura Spring Security y habilita la seguridad por método. La API es stateless: no mantiene una sesión de servidor y cada petición protegida debe incluir su credencial. La cadena permite públicamente las rutas de autenticación `/auth/**`, la documentación, `/info`, la consola H2 y las rutas `GET` de la interfaz estática; el resto requiere autenticación.

`JwtAuthenticationFilter` (`src/main/java/com/taskflow/security/JwtAuthenticationFilter.java`) se ejecuta antes del filtro de autenticación de usuario y contraseña. Cuando encuentra un token Bearer, `JwtService` (`src/main/java/com/taskflow/security/JwtService.java`) valida y procesa el JWT; el filtro establece la autenticación correspondiente en el contexto de seguridad para que los controladores puedan atender la petición. La política stateless evita depender de una sesión previa.

La cadena distingue **401** para una petición sin autenticación válida y **403** para una identidad autenticada que no tiene permiso. La autorización basada en la ruta se configura en `SecurityConfig`; la comprobación que depende del propietario del proyecto vive en `ProjectSecurity` (`src/main/java/com/taskflow/security/ProjectSecurity.java`) y se aplica con `@PreAuthorize` al borrado de proyectos. Esa regla permite el borrado al propietario o a un administrador. También se permiten los despachos de tipo `ERROR` para que errores de enrutamiento —como un 404— no se conviertan en un 401.

## Organización de los tests

Los tests están en `src/test/java/com/taskflow/`, agrupados por alcance:

| Grupo | Qué verifica | Ejemplos |
| --- | --- | --- |
| `unit` | Reglas de dominio y comportamiento de servicios con dependencias aisladas. | `TaskValidationTest` (`src/test/java/com/taskflow/unit/TaskValidationTest.java`), `TaskServiceTest` (`src/test/java/com/taskflow/unit/TaskServiceTest.java`). |
| `slice` | Una parte concreta de Spring: MVC/controladores o persistencia/repositorios. | `TaskControllerTest` (`src/test/java/com/taskflow/slice/TaskControllerTest.java`), `TaskRepositoryTest` (`src/test/java/com/taskflow/slice/TaskRepositoryTest.java`). |
| `integration` | Contexto de aplicación y recorridos que combinan componentes, incluyendo seguridad. | `TaskflowApiApplicationTests` (`src/test/java/com/taskflow/integration/TaskflowApiApplicationTests.java`), `SecurityRulesTest` (`src/test/java/com/taskflow/integration/SecurityRulesTest.java`), `FlujoCompletoE2ETest` (`src/test/java/com/taskflow/integration/FlujoCompletoE2ETest.java`). |

La ejecución habitual usa H2 en memoria para los tests de persistencia y no necesita Docker. `TaskRepositoryPostgresIT` (`src/test/java/com/taskflow/integration/TaskRepositoryPostgresIT.java`) es la prueba opcional con PostgreSQL real mediante Testcontainers; requiere Docker y se activa con `mvn test -Ddocker.tests=true`. La configuración de dependencias y perfiles de test está en `pom.xml`.
Las fechas límite se validan en `Task` (`src/main/java/com/taskflow/model/Task.java`).
