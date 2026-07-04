# Parking Microservice

Microservicio por capas para control de espacios de estacionamiento y tickets de entrada/salida.

## Stack

- Kotlin
- Spring Boot 4
- Spring Data JPA
- PostgreSQL
- OAuth2 Resource Server con Cognito

## Endpoints

- `GET /api/parking-spaces/available`: público
- `POST /api/parking/entries`: privado
- `POST /api/parking/exits`: privado

## Estructura

- `controllers`: expone la API REST
- `services`: contiene la lógica de negocio
- `repositories`: acceso a datos
- `entities`: modelo JPA
- `dto`: contratos de entrada y salida
- `mappers`: conversiones entre entidades y DTOs
- `exceptions`: errores de dominio y manejo global

## Autor

Fernando Socasi