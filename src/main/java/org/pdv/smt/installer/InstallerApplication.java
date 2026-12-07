package org.pdv.smt.installer;

import java.io.IOException;
import java.util.Objects;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class InstallerApplication extends Application {
  private void registrarTempo(String etapa, long inicio) {

    double tempo = (System.nanoTime() - inicio) / 1_000_000.0;

    System.out.printf("[PERFORMANCE] %s: %.2f ms%n", etapa, tempo);
  }

  @Override
  public void start(Stage stage) throws IOException {

    long inicio = System.nanoTime();

    FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/views/installer.fxml")));

    long inicioFXML = System.nanoTime();

    var root = loader.load();

    registrarTempo("Carregamento FXML", inicioFXML);

    long inicioScene = System.nanoTime();

    Scene scene = new Scene((Parent) root, 640, 540);

    registrarTempo("Criacao da Scene", inicioScene);

    stage.setTitle("SMT Installer");
    stage.setScene(scene);
    stage.setResizable(false);

    long inicioIcone = System.nanoTime();

    stage.getIcons().add(new Image(getClass().getResourceAsStream("/images/logo-smt.png")));

    registrarTempo("Carregamento do icone", inicioIcone);

    long inicioStage = System.nanoTime();

    stage.show();

    registrarTempo("Exibicao da interface", inicioStage);
    registrarTempo("Inicializacao do Stage", inicio);
  }
}
