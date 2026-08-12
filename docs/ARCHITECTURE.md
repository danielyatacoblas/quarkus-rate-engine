# Diseño del motor de tarifas

Las reglas se almacenan como datos versionados, no como código ejecutable. El motor las ordena por prioridad y versión y selecciona la primera coincidencia. Los campos nulos representan `ANY`, lo que permite reglas específicas y un fallback explícito.

```text
RateRequest → RuleCatalog (Caffeine) → matching determinista → cálculo monetario → RateQuote explicable
                    ↑
             PostgreSQL/Flyway
                    ↑
       alta/desactivación invalida toda la caché
```

El cálculo usa `BigDecimal` y redondeo `HALF_UP` a dos decimales. Cada respuesta conserva regla, versión, fórmula explicada y tiempo de evaluación. Una modificación de reglas invalida el catálogo, evitando esperar el TTL de cinco minutos.
