---
id: security
status: approved
---

# Seguridad de ToolRent con Keycloak

## Resumen

`SecurityConfig` configura la API como OAuth2 Resource Server, valida los JWT del realm `toolrent` y aplica las reglas de acceso antes de llegar a los controllers. `KeycloakJwtAuthenticationConverter` transforma los roles de `realm_access` en authorities y `SecurityErrorHandler` responde los rechazos con `ProblemDetail`. Los controllers, services, repositories, DTOs y el `GlobalExceptionHandler` existentes no cambian.

## Endpoints

| Método | Ruta | Recibe | Devuelve |
|--------|------|--------|----------|
| POST | `/api/v1/equipment` | `EquipmentRequest` | `EquipmentResponse` |
| GET | `/api/v1/equipment` | Sin cuerpo | `List<EquipmentResponse>` |
| GET | `/api/v1/equipment/{id}` | Sin cuerpo; `Long id` en la ruta | `EquipmentResponse` |
| POST | `/api/v1/rentals` | `RentalRequest` | `RentalResponse` |

## Modelo de datos

- Sin elementos.

## Clases por capa

### `shared.security`

- `SecurityConfig`: declara el `SecurityFilterChain` y habilita el resource server con el conversor de JWT. Desactiva CSRF y las sesiones porque la autenticación usa exclusivamente el encabezado `Authorization: Bearer <token>`. Autoriza `GET /api/v1/equipment` y `GET /api/v1/equipment/{id}` con `ADMIN` o `CUSTOMER`, y `POST /api/v1/equipment` y `POST /api/v1/rentals` solo con `ADMIN`; cualquier otro pedido exige autenticación. Registra el mismo manejador para los errores de autenticación y de acceso denegado.
- `KeycloakJwtAuthenticationConverter`: componente que implementa `Converter<Jwt, AbstractAuthenticationToken>`. Lee la lista `roles` dentro del claim `realm_access`, convierte cada valor en una authority con el prefijo `ROLE_` y crea un `JwtAuthenticationToken`. Un token sin ese claim o sin roles queda autenticado pero sin authorities, por lo que los endpoints protegidos le responden 403.
- `SecurityErrorHandler`: componente que implementa `AuthenticationEntryPoint` y `AccessDeniedHandler`. Ante un token ausente, vencido o inválido responde 401 con `detail` igual a `Se necesita un token válido`; ante un token válido sin el rol requerido responde 403 con `detail` igual a `No tiene permiso para esta operación`. Ambas respuestas usan `application/problem+json` y un `ProblemDetail`, sin exponer detalles técnicos.
- La configuración declara `spring.security.oauth2.resourceserver.jwt.issuer-uri` en `application.yaml` como `${KEYCLOAK_ISSUER_URI:http://localhost:8180/realms/toolrent}`. El `JwtDecoder` autoconfigurado valida el issuer, la firma y las fechas de vigencia mediante los metadatos y las claves públicas del realm; no se agrega validación de audience. El `../../../pom.xml` suma `spring-boot-starter-security`, `spring-boot-starter-oauth2-resource-server` y, con alcance de test, `spring-security-test`.
- `../../../compose.yaml` suma Keycloak junto a PostgreSQL, con la imagen oficial en modo desarrollo y el puerto `8180` de la máquina publicado, porque ToolRent usa el `8080`. Al arrancar importa `keycloak/toolrent-realm.json`, donde el realm `toolrent` queda definido como código con los roles `ADMIN` y `CUSTOMER`, un usuario de prueba por rol y un cliente habilitado para pedir tokens con usuario y contraseña.

### `catalog`

- `EquipmentScenarioTests`: se modifica para enviar cada pedido con un token de prueba con el rol `ADMIN`, creado con `jwt()` de `spring-security-test`, sin levantar Keycloak.

### `rental`

- `RentalScenarioTests`: se modifica para enviar cada pedido con un token de prueba con el rol `ADMIN`, creado con `jwt()` de `spring-security-test`, sin levantar Keycloak.

## Alternativas

- **Decisión:** Validar los tokens de Keycloak.
  - **Opción elegida:** OAuth2 Resource Server con JWT e `issuer-uri`.
  - **Opciones descartadas:** Un filtro propio para validar JWT o introspección de tokens opacos.
  - **Motivo:** El resource server ya integra la validación de issuer, firma y vencimiento con Spring Security; no hace falta implementar criptografía propia ni consultar Keycloak en cada pedido.
- **Decisión:** Configurar el issuer del realm.
  - **Opción elegida:** La variable de entorno `KEYCLOAK_ISSUER_URI`, con `http://localhost:8180/realms/toolrent` como valor local por defecto.
  - **Opciones descartadas:** Fijar una única URL para todos los entornos o configurar solo `jwk-set-uri`.
  - **Motivo:** La variable permite usar la misma aplicación con Keycloak en distintos entornos, mientras `issuer-uri` también comprueba que el claim `iss` coincida exactamente con el realm esperado.
- **Decisión:** Convertir los roles y autorizar los endpoints.
  - **Opción elegida:** Un conversor para `realm_access.roles` y reglas por método HTTP y ruta en `SecurityFilterChain`.
  - **Opciones descartadas:** Usar los claims `scope` o `scp`, o distribuir anotaciones `@PreAuthorize` en los controllers.
  - **Motivo:** El conversor respeta el formato de roles definido por la spec y la cadena de filtros concentra las reglas sin modificar los controllers existentes.
- **Decisión:** Responder los errores de seguridad.
  - **Opción elegida:** `SecurityErrorHandler`, registrado como `AuthenticationEntryPoint` y `AccessDeniedHandler`.
  - **Opciones descartadas:** Las respuestas predeterminadas de Spring Security o nuevos métodos en `GlobalExceptionHandler`.
  - **Motivo:** Los rechazos del filtro ocurren antes del controller y no los atrapa el advice; el manejador específico garantiza los `ProblemDetail` y mensajes de la spec, mientras el handler global conserva los errores de validación y negocio.
- **Decisión:** Mantener el realm `toolrent` como código.
  - **Opción elegida:** El archivo `../../../keycloak/toolrent-realm.json`, importado por Keycloak al arrancar.
  - **Opciones descartadas:** Crear y configurar el realm a mano en la consola de Keycloak.
  - **Motivo:** El archivo deja versionados los roles, los usuarios de prueba y el cliente, y permite reproducir el realm sin pasos manuales.
- **Decisión:** Autenticar los pedidos en `EquipmentScenarioTests` y `RentalScenarioTests`.
  - **Opción elegida:** Un token de prueba con el rol `ADMIN`, creado con `jwt()` de `spring-security-test`.
  - **Opciones descartadas:** Levantar un Keycloak real con Testcontainers.
  - **Motivo:** `jwt()` cubre la autenticación y autorización de estos tests sin sumar un contenedor ni depender de la configuración y disponibilidad de Keycloak.
