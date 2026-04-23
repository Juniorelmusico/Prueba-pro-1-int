package ec.edu.iswz3104.saludvital;

import ec.edu.iswz3104.saludvital.routes.FileTransferRoute;
import ec.edu.iswz3104.saludvital.validation.CsvValidationProcessor;
import org.apache.camel.main.Main;

public class MainApp {

    public static void main(String[] args) throws Exception {
        Main main = new Main();
        main.bind("csvValidationProcessor", new CsvValidationProcessor());
        main.configure().addRoutesBuilder(new FileTransferRoute());
        main.run(args);
    }
}
