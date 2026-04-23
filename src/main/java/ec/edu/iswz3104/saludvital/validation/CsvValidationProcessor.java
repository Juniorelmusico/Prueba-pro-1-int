package ec.edu.iswz3104.saludvital.validation;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Set;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;

public class CsvValidationProcessor implements Processor {

    private static final String EXPECTED_HEADER = "patient_id,full_name,appointment_date,insurance_code";
    private static final Set<String> VALID_INSURANCE = Set.of("IESS", "PRIVADO", "NINGUNO");

    @Override
    public void process(Exchange exchange) {
        String body = exchange.getIn().getBody(String.class);
        ValidationResult result = validate(body);
        exchange.setProperty("isValid", result.isValid());
        exchange.setProperty("validationMessage", result.getMessage());
    }

    private ValidationResult validate(String csvContent) {
        if (csvContent == null || csvContent.isBlank()) {
            return new ValidationResult(false, "Archivo vacio.");
        }

        String normalized = csvContent.replace("\r", "");
        String[] lines = normalized.split("\n");
        if (lines.length < 2) {
            return new ValidationResult(false, "No contiene filas de datos.");
        }

        if (!EXPECTED_HEADER.equals(lines[0].trim())) {
            return new ValidationResult(false, "Encabezado invalido.");
        }

        for (int i = 1; i < lines.length; i++) {
            String row = lines[i].trim();
            if (row.isEmpty()) {
                continue;
            }

            String[] fields = row.split(",", -1);
            if (fields.length != 4) {
                return new ValidationResult(false, "Fila " + (i + 1) + " con cantidad de columnas invalida.");
            }

            for (String field : fields) {
                if (field == null || field.trim().isEmpty()) {
                    return new ValidationResult(false, "Fila " + (i + 1) + " tiene campos vacios.");
                }
            }

            String appointmentDate = fields[2].trim();
            try {
                LocalDate.parse(appointmentDate);
            } catch (DateTimeParseException e) {
                return new ValidationResult(false, "Fila " + (i + 1) + " con fecha invalida: " + appointmentDate);
            }

            String insuranceCode = fields[3].trim();
            if (!VALID_INSURANCE.contains(insuranceCode)) {
                return new ValidationResult(false, "Fila " + (i + 1) + " con insurance_code invalido: " + insuranceCode);
            }
        }

        return new ValidationResult(true, "Archivo valido.");
    }
}
