# Quarkus Rate Engine

## Objetivo del proyecto

Demostrar un motor Java 17 de baja latencia que selecciona reglas versionadas,
calcula importes con precisión decimal y explica cada decisión. Quarkus,
Caffeine y PostgreSQL sostienen el backend; la consola React permite explorar
cotizaciones, catálogo y rendimiento.

## Evidencia visual

![Estudio de tarifas RateEngine](docs/screenshots/dashboard-desktop.png)

| Arquitectura | Flujo funcional | GitFlow |
|---|---|---|
| ![Arquitectura](diagrams/rendered/architecture.svg) | ![Flujo](diagrams/rendered/flow.svg) | ![GitFlow](diagrams/rendered/gitflow.svg) |

Disponible también la [vista móvil](docs/screenshots/dashboard-mobile.png).

## Consola web

```bash
cd frontend
npm ci
npm run dev
```

La UI abre en `http://localhost:5179` y enruta la API hacia
`http://localhost:8097`.

Motor de tarifas de baja latencia con Java 17, Quarkus 3.33 LTS, PostgreSQL, Flyway y caché Caffeine. Evalúa reglas versionadas y devuelve una explicación auditable del cálculo.

## Capacidades

- Selección determinista por prioridad, versión y condiciones `product/tier/risk`.
- Dinero con `BigDecimal`, fórmula explícita y redondeo controlado.
- Catálogo Caffeine con métricas e invalidación inmediata al cambiar reglas.
- API de alta, consulta y desactivación lógica de reglas.
- OpenAPI en `/q/openapi`, health en `/q/health` y Prometheus en `/q/metrics`.
- Build JVM y Dockerfiles para JVM/native image.
- Pruebas unitarias y API contra PostgreSQL real mediante Dev Services.

## Ejecutar

```bash
docker compose up -d --wait
./gradlew quarkusDev
```

```bash
curl -X POST http://localhost:8097/api/v1/rates/quote \
  -H 'Content-Type: application/json' \
  -d '{"product":"EXPRESS","customerTier":"PLATINUM","riskBand":"LOW","baseAmount":100,"currency":"PEN"}'
```

La semilla selecciona `PLATINUM_LOW_RISK` y devuelve tarifa `1.00`, total `101.00` y tres líneas de explicación.

## Builds

```bash
./gradlew clean test quarkusBuild
./gradlew quarkusBuild -Dquarkus.native.enabled=true -Dquarkus.native.container-build=true
```

El segundo comando usa un builder GraalVM en Docker y produce el ejecutable consumido por `src/main/docker/Dockerfile.native-micro`.

Consulta [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) para las decisiones del modelo.
