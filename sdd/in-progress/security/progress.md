---
id: security
---

# Seguridad de ToolRent con Keycloak

## Sesiones

### T1
- Hizo: Configuró la validación de JWT y los errores de seguridad, agregó el realm de Keycloak, adaptó los tests existentes con tokens ADMIN y creó los escenarios E7, E8 y E9.
- Evidencia: `./mvnw -DskipTests verify` terminó en `BUILD SUCCESS`; `./mvnw -Dtest='*ArchitectureTests' test` corrió 17 tests sin fallas; `./scripts/verify.sh` salió con código 1 en `1/3 Entorno` porque Docker no está corriendo.
- Bloqueo: `docker info` y `./scripts/verify.sh` confirmaron que Docker no está corriendo, por lo que no se ejecutaron los tests de escenario con Testcontainers; se necesita levantar Docker y reanudar T1 para correr la verificación completa.

### T1
- Hizo: Levantó Docker y corrigió los escenarios de tokens vencido y modificado para simular un JWT inválido con `BadJwtException`.
- Evidencia: `./scripts/verify.sh` terminó en `BUILD SUCCESS`, con 36 tests corridos, 0 fallas y 0 errores.

### T2
- Hizo: Autorizó el listado y la consulta de equipos para ADMIN y CUSTOMER, y agregó los escenarios E1, E2, E3 y E4.
- Evidencia: `./scripts/verify.sh` terminó en `BUILD SUCCESS`, con 40 tests corridos, 0 fallas y 0 errores.

### T3
- Hizo: Restringió el alta de equipos y los alquileres a ADMIN, y agregó los escenarios E5, E6, E10 y E11.
- Evidencia: `./scripts/verify.sh` terminó en `BUILD SUCCESS`, con 44 tests corridos, 0 fallas y 0 errores.
