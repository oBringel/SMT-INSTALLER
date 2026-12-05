package org.pdv.smt.installer;

import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.pdv.smt.installer.model.Architecture;
import org.pdv.smt.installer.model.Manifest;
import org.pdv.smt.installer.model.Modulo;
import org.pdv.smt.installer.model.OperatingSystem;
import org.pdv.smt.service.DownloadService;
import org.pdv.smt.service.InstallerService;
import org.pdv.smt.service.ManifestService;
import org.pdv.smt.service.PlatformService;

import java.io.IOException;
import java.nio.file.Path;

public class InstallerApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        PlatformService platformService = new PlatformService();
        OperatingSystem sistema = platformService.detectarSistema();
        Architecture arquitetura = platformService.detectarArquitetura();

        System.out.println("Sistema operacional: " + sistema);
        System.out.println("Arquitetura: " + arquitetura);

        ManifestService service = new ManifestService();
        Manifest manifest = service.carregarManifesto();

        DownloadService downloadService = new DownloadService();
        InstallerService installerService = new InstallerService();

        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);





        for (Modulo modulo : manifest.modules()) {
            System.out.println("Nome: " + modulo.nome());
            Button button = new Button(modulo.nome());
            button.setPrefWidth(250);

            button.setOnAction(actionEvent -> {
                String url = manifest.baseUrl() + modulo.arquivo();
                button.setDisable(true);
                Task<Path> task = new Task<Path>() {
                    @Override
                    protected Path call() throws Exception {
                        return downloadService.download(
                                url,
                                modulo.arquivo()
                        );
                    }
                };

                task.setOnSucceeded(e -> {
                    try {
                        Path arquivo = task.getValue();
                        System.out.println("Arquivo aguardando validacao.");
                        installerService.instalarModulo(arquivo);
                        System.out.println("Instalador acionado");
                    }catch (Exception ex){
                        ex.printStackTrace();
                    }finally {
                        button.setDisable(false);
                    }
                });

                task.setOnFailed(e ->{

                    task.getException().printStackTrace();

                    button.setDisable(false);
                });

                Thread thread = new Thread(task);
                thread.setDaemon(true);
                thread.start();
            });

            root.getChildren().add(button);
        }

        Scene scene = new Scene(root, 600, 400);
        stage.setTitle("SMT Installer");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }
}