---
id: security
status: approved
---

# Seguridad de ToolRent con Keycloak

## Tareas

### [ ] T1: Configurar la validación de JWT, los errores de autenticación y el realm de Keycloak, y adaptar EquipmentScenarioTests y RentalScenarioTests para enviar un token de prueba con el rol ADMIN.
- Cubre: E7, E8, E9
- Tests: E7, E8, E9 en SecurityScenarioTests
- Skills: clean-code, error-handling, solid, testing

### [ ] T2: Autorizar el listado y la consulta de equipos para administradores y clientes.
- Cubre: E1, E2, E3, E4
- Tests: E1, E2, E3, E4 en SecurityScenarioTests
- Skills: clean-code, testing

### [ ] T3: Restringir el alta de equipos y los alquileres a administradores.
- Cubre: E5, E6, E10, E11
- Tests: E5, E6, E10, E11 en SecurityScenarioTests
- Skills: clean-code, error-handling, testing
