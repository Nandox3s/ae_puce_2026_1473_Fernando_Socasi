# Events Microservice

Microservicio por capas para la gestión de eventos, asistentes y reservas.

## Stack

- Kotlin
- Spring Boot
- Spring Data JPA
- H2
- OAuth2 Resource Server con Cognito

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