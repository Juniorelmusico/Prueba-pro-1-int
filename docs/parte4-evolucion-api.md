# Parte 4 - Evolucion futura del proceso mediante API

## 4.1 Propuesta de mejora

La parte que conviene optimizar con API es la entrega de pre-registros desde Admisiones hacia Facturacion, reemplazando el intercambio por carpetas para disminuir latencia y mejorar trazabilidad transaccional.

Con API REST se logra:

- validacion mas temprana por solicitud,
- respuestas inmediatas al emisor,
- mejor control de errores con codigos HTTP,
- correlacion por `request_id` o `transaction_id`,
- menor riesgo operativo por manipulacion manual de archivos.

## 4.2 Diseno de API REST minima

### Recurso principal

- `pre-registrations`

### Endpoints propuestos

1. **POST `/api/v1/pre-registrations`**
   - Crea/recibe un lote de pre-registros para facturacion.

2. **GET `/api/v1/pre-registrations/{batchId}`**
   - Consulta estado de procesamiento del lote.

### Metodo HTTP y request/response

#### POST `/api/v1/pre-registrations`

Request JSON:

```json
{
  "sourceSystem": "ADMISIONES",
  "sentAt": "2026-04-22T10:30:15Z",
  "records": [
    {
      "patientId": "1001",
      "fullName": "Ana Perez",
      "appointmentDate": "2026-05-10",
      "insuranceCode": "IESS"
    }
  ]
}
```

Response `202 Accepted`:

```json
{
  "batchId": "bch_20260422_103015_001",
  "status": "RECEIVED",
  "acceptedRecords": 1,
  "rejectedRecords": 0
}
```

#### GET `/api/v1/pre-registrations/{batchId}`

Response `200 OK`:

```json
{
  "batchId": "bch_20260422_103015_001",
  "status": "PROCESSED",
  "processedAt": "2026-04-22T10:31:05Z",
  "acceptedRecords": 1,
  "rejectedRecords": 0,
  "errors": []
}
```

### Codigos de estado sugeridos

- `202 Accepted`: lote recibido correctamente.
- `200 OK`: consulta de estado exitosa.
- `400 Bad Request`: estructura o datos invalidos.
- `409 Conflict`: lote duplicado.
- `500 Internal Server Error`: error no controlado.

## 4.3 Documentacion del contrato (OpenAPI)

La especificacion breve del contrato se encuentra en:

- `docs/openapi-saludvital.yaml`
