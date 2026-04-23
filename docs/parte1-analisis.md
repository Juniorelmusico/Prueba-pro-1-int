# Parte 1 - Comprension y analisis del caso

## 1) Problema principal de integracion

El problema principal es que la integracion entre Admisiones y Facturacion depende de tareas manuales sobre archivos CSV (copiar, revisar, respaldar, procesar y eliminar), lo que genera errores operativos y falta de control del ciclo de vida del archivo.

Como consecuencia, existen reprocesamientos, perdida de informacion, datos inconsistentes y baja trazabilidad sobre que archivo fue procesado, con que resultado y en que momento.

## 2) Justificacion del estilo File Transfer en el contexto actual

En el escenario actual no existe API disponible en el sistema de Admisiones, por lo que File Transfer es una estrategia razonable para una primera fase de integracion porque:

- reutiliza la capacidad ya existente de generar CSV,
- requiere baja complejidad de adopcion inicial,
- permite automatizar rapidamente el flujo manual actual,
- reduce errores humanos al estandarizar validacion y ruteo,
- crea una base de trazabilidad sin depender de cambios profundos en sistemas legacy.

## 3) Riesgos y limitaciones frente a integracion basada en APIs

1. **Mayor latencia:** la informacion viaja por lotes y no en tiempo real.
2. **Control transaccional limitado:** es mas dificil garantizar confirmaciones finas por registro.
3. **Riesgo de duplicados o reproceso:** si no se controla ciclo de vida del archivo, se puede procesar dos veces.
4. **Menor observabilidad:** la trazabilidad suele ser por archivo, no por evento/operacion granular.
5. **Acoplamiento al formato CSV:** cambios en columnas o formato impactan directamente el proceso.
6. **Seguridad y gobernanza mas basicas:** el intercambio por carpetas tiene menos capacidades nativas que una API gestionada.
