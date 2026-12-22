# DT-011: IDENTIDAD DEL USUARIO TOMADA DE UN HEADER CONTROLADO POR EL CLIENTE

**Proyecto:** MultIAZ — Plataforma de Predicción Especializada  
**Sprint detectado:** Sprint 7  
**Historia afectada:** HU-03.1 (CA4 y CA5)  
**Prioridad:** Alta  
**Sprint destino:** Sprint 7  
**Autor:** Miguel Angel Zhunio Remache  
**Fecha:** 21 de Diciembre de 2026

---

## Descripción

El Prediction Orchestrator identifica al usuario con el header `X-User-Id`, que envía la app Flutter. Ese valor lo controla el cliente: cualquier usuario autenticado podía enviar el id de otro usuario y el Orchestrator lo aceptaba como propio.

Se detectó al diseñar T-HU031.2. Los endpoints de lectura del historial (`GET /predictions` y `GET /predictions/{id}`) filtran por usuario; si la identidad viene de un header que el cliente puede modificar, no se pueden cumplir el CA4 (identidad tomada del JWT validado) ni el CA5 (una predicción ajena devuelve `404`) de HU-03.1.

Había un segundo camino para saltarse el control: el contenedor del Orchestrator publicaba su puerto en el host, así que se podía llamar sin pasar por el API Gateway.

Se registró como trabajo no planificado en la sección 3.5 del Sprint Backlog 7 antes de ejecutarlo.

## Estado Anterior

| Punto | Comportamiento |
|---|---|
| `api-gateway` | Validaba la firma del JWT y reenviaba la petición con los headers del cliente, incluido `X-User-Id`, sin tocarlo. |
| `prediction-orchestrator` | Leía `X-User-Id` y lo usaba como dueño de la predicción. |
| `docker-compose.yml` | El contenedor `prediction-orchestrator-multiaz` publicaba su puerto en el host. |

## Solución Aplicada

1. **`JwtAuthFilter` (api-gateway):** tras validar el token, toma el claim `sub` como identidad y envuelve la petición en un `HttpServletRequestWrapper` (`UserIdHeaderRequest`) que sobrescribe `X-User-Id` con ese valor. Cualquier `X-User-Id` enviado por el cliente se descarta. El header aparece una sola vez en `getHeader`, `getHeaders` y `getHeaderNames`.
2. **Token sin `sub`:** se rechaza con `401`, en lugar de reenviar la petición sin identidad.
3. **Pruebas:** se agregó a `JwtAuthFilterTest` el caso de ruta protegida sin header `Authorization` (`401`).
4. **docker-compose:** se eliminó la publicación de puertos del Orchestrator. Solo es accesible desde la red interna, a través del gateway.

| Commit | Cambio |
|---|---|
| `fdd5113` | Sobrescribir `X-User-Id` con el subject del JWT |
| `38d2baa` | Sobrescribir `X-User-Id` también en `getHeaders` |
| `e8c2869` | Listar `X-User-Id` una sola vez en `getHeaderNames` |
| `e27e9e4` | Rechazar con `401` los tokens sin subject |
| `4b21caa` | Prueba de ruta protegida sin header `Authorization` |
| `d5c9145` | Quitar los puertos publicados del Orchestrator |

## Criterios de aceptación

1. Una petición con el token del usuario A y `X-User-Id` del usuario B llega al Orchestrator con el id de A.
2. Un token válido sin claim `sub` es rechazado con `401`.
3. El Orchestrator no es accesible desde el host sin pasar por el API Gateway.

## Verificación

Verificado de punta a punta el 10/12/2026:

- Token de A con `X-User-Id` de B → el Orchestrator guardó la predicción con el id de A.
- El puerto del Orchestrator ya no está publicado en el host.
- En T-HU031.2 se confirmó con `curl` vía gateway que un `X-User-Id` falsificado se ignora en `GET /predictions`.

## Impacto

Desbloquea los CA4 y CA5 de HU-03.1. Cierra también el riesgo de seguridad de `POST /predictions` señalado en las Notas del Sprint Backlog 7: la escritura ya no confía en el header del cliente.

Pendiente: completar las horas reales en la sección 3.5 del Sprint Backlog 7.
