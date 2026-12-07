package org.pdv.smt.controller;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javafx.fxml.FXML;
import javafx.concurrent.Task;
import javafx.scene.control.ProgressIndicator;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.TilePane;

import org.pdv.smt.installer.model.Architecture;
import org.pdv.smt.installer.model.Manifest;
import org.pdv.smt.installer.model.Modulo;
import org.pdv.smt.installer.model.OperatingSystem;
import org.pdv.smt.service.*;

public class InstallerController {
  @FXML private TilePane modules;
  @FXML private Label status;
  @FXML private Label platform;
  @FXML private ProgressIndicator progress;

  @FXML
  public void initialize() throws IOException {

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

    platform.setText(sistema + " • " + arquitetura);

    for (Modulo modulo : manifest.modules()) {

      System.out.println("Nome: " + modulo.nome());

      Button button = new Button(modulo.nome());
      button.setPrefWidth(265);
      button.setPrefHeight(78);
      button.getStyleClass().add("module-button");
      button.setText(modulo.nome() + "\nInstalar módulo");

      botoesModulos.add(button);

      button.setOnAction(
          actionEvent -> {
            String url = manifest.baseUrl() + modulo.arquivo();

            botoesModulos.forEach(b -> b.setDisable(true));
            progress.setVisible(true);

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
                   progress.setVisible(false);
                });

            task.setOnFailed(
                e -> {
                  status.textProperty().unbind();
                  status.setText("Falha no procedimento.");

                  task.getException().printStackTrace();

                  botoesModulos.forEach(b -> b.setDisable(false));
                   progress.setVisible(false);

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
                   progress.setVisible(false);
                });

            Thread thread = new Thread(task);
            thread.setDaemon(true);
            thread.start();
          });

      modules.getChildren().add(button);
    }

  }
}
