---
id: security
status: approved
related:
---

# Seguridad de ToolRent con Keycloak

Se necesita proteger la API de ToolRent con tokens emitidos por el realm `toolrent` de Keycloak. Los usuarios se autentican en Keycloak, que les entrega un token, y la API valida ese token en cada pedido. El rol `ADMIN` corresponde al personal de la empresa y puede realizar todas las operaciones; el rol `CUSTOMER` corresponde al cliente y solo puede listar y consultar equipos.

## Requisitos

- R1: Validar en cada pedido un token emitido por el realm `toolrent` de Keycloak. Un pedido sin token, con un token vencido o con un token modificado se rechaza con 401. Permitir listar y consultar equipos únicamente a usuarios autenticados con el rol `ADMIN` o `CUSTOMER`. Permitir dar de alta un equipo y alquilar un equipo únicamente a usuarios autenticados con el rol `ADMIN`. Rechazar con 403 un pedido con un token válido cuyo usuario no tiene el rol que exige el endpoint.

## Escenarios

### E1 (R1): Listar equipos como administrador

- **Dado:** Existe un usuario con el rol `ADMIN` y un token válido emitido por el realm `toolrent`.
- **Cuando:** El usuario solicita el listado de equipos con ese token.
- **Entonces:** Se responde 200 con el listado de equipos.

### E2 (R1): Listar equipos como cliente

- **Dado:** Existe un usuario con el rol `CUSTOMER` y un token válido emitido por el realm `toolrent`.
- **Cuando:** El usuario solicita el listado de equipos con ese token.
- **Entonces:** Se responde 200 con el listado de equipos.

### E3 (R1): Consultar un equipo como administrador

- **Dado:** Existe un equipo registrado y un usuario con el rol `ADMIN` tiene un token válido emitido por el realm `toolrent`.
- **Cuando:** El usuario solicita ese equipo por su id con ese token.
- **Entonces:** Se responde 200 con los datos del equipo.

### E4 (R1): Consultar un equipo como cliente

- **Dado:** Existe un equipo registrado y un usuario con el rol `CUSTOMER` tiene un token válido emitido por el realm `toolrent`.
- **Cuando:** El usuario solicita ese equipo por su id con ese token.
- **Entonces:** Se responde 200 con los datos del equipo.

### E5 (R1): Dar de alta un equipo como administrador

- **Dado:** Un usuario con el rol `ADMIN` tiene un token válido emitido por el realm `toolrent` y los datos del equipo son válidos.
- **Cuando:** El usuario solicita el alta del equipo con ese token.
- **Entonces:** El equipo queda registrado y se responde 201 con sus datos.

### E6 (R1): Alquilar un equipo como administrador

- **Dado:** Existe un equipo sin alquileres superpuestos para el período solicitado y un usuario con el rol `ADMIN` tiene un token válido emitido por el realm `toolrent`.
- **Cuando:** El usuario solicita el alquiler del equipo con ese token y datos válidos.
- **Entonces:** El alquiler queda registrado y se responde 201 con sus datos.

### E7 (R1): Rechazar un pedido sin token

- **Dado:** Existen equipos registrados.
- **Cuando:** Se solicita el listado de equipos sin un token.
- **Entonces:** Se responde 401 con un `ProblemDetail`.

### E8 (R1): Rechazar un pedido con un token vencido

- **Dado:** Existe un equipo registrado y un token emitido por el realm `toolrent` está vencido.
- **Cuando:** Se solicita ese equipo por su id con el token vencido.
- **Entonces:** Se responde 401 con un `ProblemDetail`.

### E9 (R1): Rechazar un pedido con un token modificado

- **Dado:** Un token emitido por el realm `toolrent` fue modificado y los datos del equipo son válidos.
- **Cuando:** Se solicita el alta del equipo con el token modificado.
- **Entonces:** No se registra el equipo y se responde 401 con un `ProblemDetail`.

### E10 (R1): Rechazar un alta de equipo como cliente

- **Dado:** Un usuario con el rol `CUSTOMER` tiene un token válido emitido por el realm `toolrent` y los datos del equipo son válidos.
- **Cuando:** El usuario solicita el alta del equipo con ese token.
- **Entonces:** No se registra el equipo y se responde 403 con un `ProblemDetail`.

### E11 (R1): Rechazar un alquiler como cliente

- **Dado:** Existe un equipo sin alquileres superpuestos para el período solicitado y un usuario con el rol `CUSTOMER` tiene un token válido emitido por el realm `toolrent`.
- **Cuando:** El usuario solicita el alquiler del equipo con ese token y datos válidos.
- **Entonces:** No se registra el alquiler y se responde 403 con un `ProblemDetail`.

## Fuera de alcance

- Que el cliente solicite un alquiler y el personal lo apruebe.

## Preguntas abiertas

- ¿El token debe enviarse en el encabezado `Authorization` con el esquema `Bearer`?
  Respuesta: Sí.
- ¿Cuál es la URL del issuer del realm `toolrent` que debe usar la API para validar los tokens?
  Respuesta: Lo define el design, porque depende de dónde corre Keycloak.
- ¿En qué claim del token se encuentran los roles y cómo se representan `ADMIN` y `CUSTOMER`?
  Respuesta: En `realm_access`. Cómo los lee la app lo define el design.
- ¿La API debe validar el audience del token y, en ese caso, con qué valor?
  Respuesta: No. Hoy el realm entrega tokens a una sola aplicación, ToolRent.
- ¿Qué mensajes deben incluir los `ProblemDetail` de las respuestas 401 y 403?
  Respuesta: El 401, `"detail": "Se necesita un token válido"`. El 403, `"detail": "No tiene permiso para esta operación"`.
