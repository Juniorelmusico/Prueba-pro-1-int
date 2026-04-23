package ec.edu.iswz3104.saludvital.routes;

import org.apache.camel.builder.RouteBuilder;

public class FileTransferRoute extends RouteBuilder {

    @Override
    public void configure() {
        from("file:data/input?include=.*\\.csv&readLock=changed&readLockMinAge=1000&delete=true")
            .routeId("saludvital-file-transfer")
            .log("Iniciando procesamiento del archivo: ${header.CamelFileName}")
            .process("csvValidationProcessor")
            .choice()
                .when(exchangeProperty("isValid").isEqualTo(true))
                    .log("Archivo valido: ${header.CamelFileName}. ${exchangeProperty.validationMessage}")
                    .to("file:data/output?fileName=${header.CamelFileName}")
                    .to("file:data/archive?fileName=${file:name.noext}_${date:now:yyyy-MM-dd_HHmmss}.${file:ext}")
                    .log("Archivo enviado a output y archivado con timestamp.")
                .otherwise()
                    .log("Archivo invalido: ${header.CamelFileName}. Motivo: ${exchangeProperty.validationMessage}")
                    .to("file:data/error?fileName=${header.CamelFileName}")
                    .to("file:data/archive?fileName=${file:name.noext}_INVALID_${date:now:yyyy-MM-dd_HHmmss}.${file:ext}")
                    .log("Archivo enviado a error y archivado para trazabilidad.")
            .end();
    }
}
