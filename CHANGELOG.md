# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/)
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- Prediction history endpoints in Prediction Orchestrator: `GET /predictions` and `GET /predictions/{id}` (owner-scoped, foreign predictions return 404)
- Unit tests for prediction history (PredictionService, PredictionController)
- Flutter API base URL configurable per environment via `--dart-define=API_GATEWAY_URL`
- DT-010 and DT-011 technical debt records

### Changed
- Request/response DTOs in auth-service and prediction-orchestrator converted to Java records

### Fixed
- API Gateway decodes `jwt.secret` from Base64 like auth-service, so valid tokens are no longer rejected with 401 (DT-010)
- API Gateway overwrites `X-User-Id` with the JWT subject and rejects tokens without subject (DT-011)
- Prediction Orchestrator port no longer published on the host (DT-011)
- jjwt artifacts aligned to 0.12.7

## [0.6.0] - 2026-09-26

### Added
- resolve container naming conventions
- remove junk code and organize it
- organize the entire repository

## [0.5.0] - 2026-05-08

### Added
- Auth Service with registration, login, and JWT authentication
- API Gateway with Spring Cloud Gateway MVC
- Eureka Service Discovery
- Spring Cloud Config Server
- Model Registry Service with MongoDB
- RabbitMQ message broker
- Redis cache
- PostgreSQL databases for core services
- MongoDB for Model Registry
- MinIO object storage
- ELK Stack for centralized logging
- MailHog for local email testing
- GitHub Actions CI/CD pipeline
- AI Services directory structure (university-ranking-predictor, personality-classifier, fake-news-detector, vehicle-price-predictor, job-recommender)