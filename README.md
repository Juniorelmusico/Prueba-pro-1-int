# Integracion SaludVital - Apache Camel (File Transfer)

Este proyecto implementa una primera integracion entre Admisiones y Facturacion usando transferencia de archivos CSV, con validacion de contenido, ruteo por resultado, archivado con timestamp y trazabilidad basica.

## Estructura de carpetas

- `data/input`: entrada de archivos CSV.
- `data/output`: archivos validados correctamente.
- `data/error`: archivos invalidados por reglas de negocio.
- `data/archive`: respaldo de todo archivo procesado (validos e invalidos) con timestamp.

## Reglas de validacion CSV

Encabezado obligatorio:

`patient_id,full_name,appointment_date,insurance_code`

Un archivo se considera invalido si ocurre al menos una condicion:

- encabezado incorrecto,
- filas con campos vacios,
- `appointment_date` fuera de formato `YYYY-MM-DD`,
- `insurance_code` distinto de `IESS`, `PRIVADO` o `NINGUNO`.

## Flujo implementado con Camel

1. Camel detecta archivos `.csv` en `data/input`.
2. Se valida contenido completo del archivo.
3. Si es valido:
   - copia a `data/output` con nombre original,
   - guarda respaldo en `data/archive` con timestamp.
4. Si es invalido:
   - copia a `data/error` con nombre original,
   - guarda respaldo en `data/archive` con sufijo `_INVALID` + timestamp.
5. Se elimina el original de `input` para evitar reprocesamiento.

## Ejecucion

Requisitos:

- Java 17+
- Maven 3.9+

Comando:

```bash
mvn compile exec:java
```

## Prueba rapida con tus archivos CSV

1. Ejecuta la app (`mvn compile exec:java`).
2. Copia un CSV de prueba a `data/input`:
   - `pre_registros_validos.csv`
   - `pre_registros_invalidos.csv`
   - `pre_registros_mixtos.csv`
   - `pre_registros_bad_header.csv`
3. Revisa resultado:
   - validos en `data/output`,
   - invalidos en `data/error`,
   - todos respaldados en `data/archive`.

## Entregables de analisis y API futura

- Analisis y justificacion: `docs/parte1-analisis.md`
- Diseno de integracion File Transfer: `docs/parte2-diseno-file-transfer.md`
- Propuesta de evolucion por API: `docs/parte4-evolucion-api.md`
- Contrato OpenAPI: `docs/openapi-saludvital.yaml`
