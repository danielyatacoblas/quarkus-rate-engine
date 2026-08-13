<p align="center">
  <img src="docs/screenshots/dashboard-desktop.png" alt="Consola de tarifas Quarkus" width="820">
</p>

<h1 align="center">Quarkus Rate Engine</h1>

<p align="center"><i>Motor Java de baja latencia con reglas versionadas,
precisión decimal y explicación auditable de cada tarifa.</i></p>

<p align="center">
  <a href="https://github.com/danielyatacoblas/quarkus-rate-engine/actions/workflows/ci.yml"><img src="https://github.com/danielyatacoblas/quarkus-rate-engine/actions/workflows/ci.yml/badge.svg?branch=main" alt="CI"></a>
  <img src="https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white" alt="Java 17">
  <img src="https://img.shields.io/badge/Quarkus-3.33_LTS-4695EB?logo=quarkus&logoColor=white" alt="Quarkus">
  <img src="https://img.shields.io/badge/Caffeine-cache-ADF06F" alt="Caffeine">
  <img src="https://img.shields.io/badge/PostgreSQL-reglas-4169E1?logo=postgresql&logoColor=white" alt="PostgreSQL">
  <img src="https://img.shields.io/badge/native-ready-232F3E" alt="Native ready">
  <img src="https://img.shields.io/badge/pruebas-5_aprobadas-2EAD33" alt="5 pruebas">
  <a href="LICENSE"><img src="https://img.shields.io/badge/licencia-MIT-blue" alt="MIT"></a>
</p>

---

## Qué es

Una tarifa empresarial cambia por producto, nivel de cliente, riesgo, vigencia
y campaña. Si esas reglas terminan en una cadena de `if`, no queda claro cuál
ganó ni cómo se obtuvo el importe.

**Quarkus Rate Engine conserva reglas versionadas en PostgreSQL, selecciona de
forma determinista por prioridad y condiciones, y devuelve la explicación del
cálculo.** Caffeine mantiene el catálogo en memoria y se invalida en cuanto una
regla cambia.

---

## Probar la consola sin base de datos

```bash
git clone https://github.com/danielyatacoblas/quarkus-rate-engine.git
cd quarkus-rate-engine/frontend
npm ci
npm run dev
```

Abrir `http://localhost:5179`. Las cotizaciones y métricas son sintéticas; la
consola muestra modo demostración mientras `/q/health` no responda en `8097`.

---

## Funcionalidades

1. Alta, consulta y desactivación lógica de reglas.
2. Versionado, prioridad y condiciones `product/tier/risk`.
3. Selección determinista de la regla ganadora.
4. Cálculo monetario con `BigDecimal` y redondeo controlado.
5. Respuesta con líneas de explicación auditables.
6. Caché Caffeine con invalidación al modificar catálogo.
7. OpenAPI, health, Prometheus y Flyway.
8. Build JVM y Dockerfiles preparados para native image.

---

## Capturas

| Pantalla | Claro | Oscuro |
|---|---|---|
| Rate studio | ![Rate studio claro](docs/screenshots/01-rate-studio-light.png) | ![Rate studio oscuro](docs/screenshots/01-rate-studio-dark.png) |
| Cotizaciones | ![Cotizaciones claras](docs/screenshots/02-cotizaciones-light.png) | ![Cotizaciones oscuras](docs/screenshots/02-cotizaciones-dark.png) |
| Reglas | ![Reglas claras](docs/screenshots/03-reglas-light.png) | ![Reglas oscuras](docs/screenshots/03-reglas-dark.png) |
| Versiones | ![Versiones claras](docs/screenshots/04-versiones-light.png) | ![Versiones oscuras](docs/screenshots/04-versiones-dark.png) |
| Performance | ![Performance claro](docs/screenshots/05-performance-light.png) | ![Performance oscuro](docs/screenshots/05-performance-dark.png) |

<p align="center"><img src="docs/screenshots/dashboard-mobile.png" alt="RateEngine móvil" width="230"></p>

---

## Arquitectura y cotización

<p align="center">
  <img src="diagrams/rendered/architecture.svg" alt="Arquitectura Rate Engine" width="820">
</p>

<p align="center">
  <img src="diagrams/rendered/flow.svg" alt="Flujo de cotización" width="820">
</p>

Más detalle en [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

---

## Decisiones de diseño

- **`BigDecimal` en todo el camino monetario:** nunca se calcula dinero con
  punto flotante binario.
- **Orden determinista:** prioridad, versión y condiciones resuelven la regla
  sin depender del orden de lectura.
- **Explicación como parte del resultado:** auditar no requiere reconstruir el
  algoritmo desde logs.
- **Desactivación lógica:** una regla histórica sigue explicando cotizaciones
  pasadas.
- **Caché invalidada en escritura:** evita TTL largos con precios obsoletos.
- **Quarkus y native-ready:** el mismo dominio puede ejecutarse como JVM o
  imagen nativa según el entorno.

---

## Demo completa

Requiere Java 17, Docker y Node.js 24.

```bash
docker compose up -d --wait
./gradlew quarkusDev
```

La API escucha en `http://localhost:8097`.

```bash
curl -X POST http://localhost:8097/api/v1/rates/quote +  -H "Content-Type: application/json" +  -d '{"product":"EXPRESS","customerTier":"PLATINUM","riskBand":"LOW","baseAmount":100,"currency":"PEN"}'
```

La semilla selecciona `PLATINUM_LOW_RISK`, devuelve tarifa `1.00`, total
`101.00` y tres líneas de explicación.

---

## API y operación

| Método | Ruta | Uso |
|---|---|---|
| `POST` | `/api/v1/rates/quote` | Calcular cotización |
| `GET` | `/api/v1/rules` | Listar catálogo |
| `POST` | `/api/v1/rules` | Publicar regla |
| `DELETE` | `/api/v1/rules/{id}` | Desactivar regla |
| `GET` | `/q/openapi` | OpenAPI |
| `GET` | `/q/health` | Salud |
| `GET` | `/q/metrics` | Prometheus |

---

## Pruebas y builds

```bash
./gradlew clean test quarkusBuild --no-daemon
./gradlew quarkusBuild -Dquarkus.native.enabled=true -Dquarkus.native.container-build=true
cd frontend && npm ci && npm test && npm run build
```

| Comando | Resultado |
|---|---|
| `./gradlew quarkusDev` | Hot reload en 8097 |
| `./gradlew clean test` | Dominio y API |
| `./gradlew quarkusBuild` | Artefacto JVM |
| `pwsh scripts/verify.ps1` | Backend y frontend |
| `pwsh scripts/render-diagrams.ps1` | Diagramas reproducibles |

---

## Stack

| Capa | Tecnología |
|---|---|
| Runtime | Java 17, Quarkus 3.33 LTS |
| API | Quarkus REST Jackson, Bean Validation |
| Datos | PostgreSQL, JDBC, Flyway |
| Rendimiento | Caffeine, native-ready |
| Observabilidad | SmallRye Health, Micrometer, OpenAPI |
| Frontend | React 19, TypeScript 7, Vite 8 |
| Pruebas | Quarkus JUnit, RestAssured, AssertJ, Vitest |

---

## GitFlow

El gráfico muestra el historial real hasta `v0.3.0`: ramas de trabajo,
integración, hotfix, releases con tag y merges de retorno.

<p align="center">
  <img src="diagrams/rendered/gitflow.svg" alt="GitFlow Rate Engine" width="760">
</p>

`main` contiene releases; `develop` integra; `feature/*`, `docs/*`,
`fix/*`, `hotfix/*` y `release/*` separan cada intención. Los merges son
`--no-ff` y las versiones llevan tag.

---

## Estructura

```text
quarkus-rate-engine/
├── src/main/java/              # Reglas, cálculo, repositorio y REST
├── src/main/resources/         # Quarkus y Flyway
├── src/main/docker/            # Imágenes JVM y native
├── src/test/                   # Dominio y API
├── frontend/                   # Consola de tarifas
├── docs/                       # Arquitectura e índice
├── diagrams/                   # Mermaid y renders
├── scripts/                    # Verificación y diagramas
└── compose.yaml                # PostgreSQL local
```

---

## Autor

[Daniel Yataco Blas](https://github.com/danielyatacoblas) — autor principal
del diseño, implementación, pruebas y documentación.

## Licencia

[MIT](LICENSE) · Daniel Yataco Blas
