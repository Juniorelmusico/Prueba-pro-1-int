# Parte 2 - Diseno de la solucion File Transfer

## Carpetas involucradas

- `data/input`: carpeta observada por Camel para detectar nuevos CSV.
- `data/output`: destino de archivos validados correctamente.
- `data/error`: destino de archivos invalidados por reglas.
- `data/archive`: repositorio historico de archivos procesados con timestamp.

## Flujo de archivo propuesto

1. Admisiones deposita `pre_registros_*.csv` en `data/input`.
2. Camel toma el archivo con bloqueo de lectura para evitar conflictos.
3. Se valida estructura y contenido completo del CSV.
4. Si el archivo es valido:
   - se envia a `data/output`,
   - se genera copia en `data/archive` renombrada con timestamp.
5. Si el archivo es invalido:
   - se envia a `data/error`,
   - se genera copia en `data/archive` con sufijo `_INVALID` + timestamp.
6. El archivo original se elimina de `input` tras procesarlo para evitar reproceso.

## Validaciones aplicadas

### Regla de encabezado

Debe ser exactamente:

`patient_id,full_name,appointment_date,insurance_code`

### Reglas por fila

- ninguna columna puede estar vacia,
- `appointment_date` debe cumplir formato `YYYY-MM-DD`,
- `insurance_code` debe ser `IESS`, `PRIVADO` o `NINGUNO`.

## Criterio de archivo valido/invalido

- **Valido:** todas las filas del archivo cumplen todas las reglas.
- **Invalido:** basta una sola fila con incumplimiento para invalidar el archivo completo.

## Tratamiento de errores

- El archivo invalido se deriva a `data/error`.
- Se registra en logs el motivo de invalidacion.
- Se mantiene respaldo en `data/archive` para auditoria y analisis posterior.

## Archivado y nombre con timestamp

Patron de archivado:

- valido: `<nombre>_YYYY-MM-DD_HHmmss.csv`
- invalido: `<nombre>_INVALID_YYYY-MM-DD_HHmmss.csv`

Ejemplo:

`pre_registros_2026-04-22_103015.csv`

## Trazabilidad basica

Se registran logs con:

- nombre de archivo recibido,
- resultado de validacion,
- motivo de error (si aplica),
- carpeta destino final del archivo.
