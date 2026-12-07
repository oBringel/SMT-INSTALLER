package org.pdv.smt.installer;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.pdv.smt.installer.model.Architecture;
import org.pdv.smt.installer.model.Manifest;
import org.pdv.smt.installer.model.Modulo;
import org.pdv.smt.installer.model.OperatingSystem;
import org.pdv.smt.service.*;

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
    AdobeAirService adobeAirService = new AdobeAirService();

    List<Button> botoesModulos = new ArrayList<>();

    VBox root = new VBox(15);
    root.setAlignment(Pos.CENTER);

    Label status = new Label("Selecione um modulo");

    root.getChildren().add(status);

    for (Modulo modulo : manifest.modules()) {

      System.out.println("Nome: " + modulo.nome());

      Button button = new Button(modulo.nome());
      button.setPrefWidth(250);

      botoesModulos.add(button);

      button.setOnAction(
          actionEvent -> {
            String url = manifest.baseUrl() + modulo.arquivo();

            botoesModulos.forEach(b -> b.setDisable(true));

            Task<Void> task =
                new Task<>() {

                  @Override
                  protected Void call() throws Exception {

                    // 1. Validar plataforma
                    if (sistema != OperatingSystem.WINDOWS) {
                      throw new IOException("Plataforma ainda nao homologada.");
                    }

                    // 2. Validar dependencia
                    updateMessage("Verificando Adobe AIR...");

                    if (!adobeAirService.isAdobeAirInstalled()) {
                      updateMessage("Instalando Adobe AIR...");
                    }

                    adobeAirService.garantirAdobeAirInstalado(installerService);

                    // 3. Baixar modulo
                    updateMessage("Baixando " + modulo.nome() + "...");

                    Path arquivo = downloadService.download(url, modulo.arquivo());

                    System.out.println("Download concluido.");

                    // 4. Abrir instalador do modulo
                    updateMessage("Abrindo instalador: " + modulo.nome());

                    installerService.instalarModulo(arquivo);

                    System.out.println("Instalador acionado.");

                    return null;
                  }
                };

            status.textProperty().bind(task.messageProperty());

            task.setOnSucceeded(
                e -> {
                  status.textProperty().unbind();

                  status.setText("Instalador acionado: " + modulo.nome());

                  botoesModulos.forEach(b -> b.setDisable(false));
                });

            task.setOnFailed(
                e -> {
                  status.textProperty().unbind();
                  status.setText("Falha no procedimento.");

                  task.getException().printStackTrace();

                  botoesModulos.forEach(b -> b.setDisable(false));

                  Alert alert = new Alert(Alert.AlertType.ERROR);

                  alert.setTitle("SMT Installer");
                  alert.setHeaderText("Falha na instalacao");
                  alert.setContentText(task.getException().getMessage());

                  alert.showAndWait();
                });

            task.setOnCancelled(
                e -> {
                  status.textProperty().unbind();
                  status.setText("Procedimento cancelado.");

                  botoesModulos.forEach(b -> b.setDisable(false));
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
