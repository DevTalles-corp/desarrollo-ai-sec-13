---
id: security
---

# Seguridad de ToolRent con Keycloak

## Trazabilidad

| Requisito | Escenario | Test | Resultado |
| --- | --- | --- | --- |
| R1 | E1 | SecurityScenarioTests.listingEquipmentAsAdminReturns200 | Pasa |
| R1 | E2 | SecurityScenarioTests.listingEquipmentAsCustomerReturns200 | Pasa |
| R1 | E3 | SecurityScenarioTests.findingEquipmentAsAdminReturns200 | Pasa |
| R1 | E4 | SecurityScenarioTests.findingEquipmentAsCustomerReturns200 | Pasa |
| R1 | E5 | SecurityScenarioTests.creatingEquipmentAsAdminReturns201 | Pasa |
| R1 | E6 | SecurityScenarioTests.rentingEquipmentAsAdminReturns201 | Pasa |
| R1 | E7 | SecurityScenarioTests.listingEquipmentWithoutTokenReturns401 | Pasa |
| R1 | E8 | SecurityScenarioTests.findingEquipmentWithExpiredTokenReturns401 | Pasa |
| R1 | E9 | SecurityScenarioTests.creatingEquipmentWithModifiedTokenReturns401 | Pasa |
| R1 | E10 | SecurityScenarioTests.creatingEquipmentAsCustomerReturns403 | Pasa |
| R1 | E11 | SecurityScenarioTests.rentingEquipmentAsCustomerReturns403 | Pasa |

## Veredicto

Cumple la spec
