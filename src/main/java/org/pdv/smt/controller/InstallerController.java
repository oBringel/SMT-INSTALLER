package org.pdv.smt.controller;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.TilePane;
import org.pdv.smt.installer.model.Architecture;
import org.pdv.smt.installer.model.Manifest;
import org.pdv.smt.installer.model.Modulo;
import org.pdv.smt.installer.model.OperatingSystem;
import org.pdv.smt.monitoring.PerformanceMonitor;
import org.pdv.smt.service.*;

public class InstallerController {

  @FXML private TilePane modules;
  @FXML private Label status;
  @FXML private Label platform;
  @FXML private ProgressIndicator progress;

  private OperatingSystem sistema;
  private Architecture arquitetura;
  private Manifest manifest;

  private DownloadService downloadService;
  private InstallerService installerService;
  private AdobeAirService adobeAirService;

  private final List<Button> botoesModulos = new ArrayList<>();

  private void carregarManifestoAsync() {

    long inicio = PerformanceMonitor.iniciar();

    Task<Manifest> task =
        new Task<>() {

          @Override
          protected Manifest call() throws IOException {

            updateMessage("Carregando módulos...");

            ManifestService service = new ManifestService();

            return service.carregarManifesto();
          }
        };

    status.textProperty().bind(task.messageProperty());

    task.setOnSucceeded(
        event -> {
          status.textProperty().unbind();

          manifest = task.getValue();

          criarBotoes();

          progress.setVisible(false);

          status.setText("Selecione um módulo");

          PerformanceMonitor.finalizar("Modulos disponiveis", inicio);
        });

    task.setOnFailed(
        event -> {
          status.textProperty().unbind();

          progress.setVisible(false);

          status.setText("Falha ao carregar módulos.");

          exibirErro(task.getException().getMessage());
        });

    Thread thread = new Thread(task, "smt-manifest-loader");

    thread.setDaemon(true);
    thread.start();
  }

  // ==========================================
  // INICIALIZACAO DO CONTROLLER
  // ==========================================

  @FXML
  public void initialize() {

    long inicio = PerformanceMonitor.iniciar();

    inicializarPlataforma();
    inicializarServicos();

    progress.setVisible(true);

    carregarManifestoAsync();

    PerformanceMonitor.finalizar("Inicializacao total Controller", inicio);
  }

  // ==========================================
  // DETECCAO DA PLATAFORMA
  // ==========================================

  private void inicializarPlataforma() {

    long inicio = PerformanceMonitor.iniciar();

    PlatformService platformService = new PlatformService();

    sistema = platformService.detectarSistema();
    arquitetura = platformService.detectarArquitetura();

    platform.setText(sistema + " • " + arquitetura);

    System.out.println("Sistema operacional: " + sistema);
    System.out.println("Arquitetura: " + arquitetura);

    PerformanceMonitor.finalizar("Deteccao da plataforma", inicio);
  }

  // ==========================================
  // INICIALIZACAO DOS SERVICOS
  // ==========================================

  private void inicializarServicos() {

    long inicioDownload = PerformanceMonitor.iniciar();

    downloadService = new DownloadService();

    PerformanceMonitor.finalizar("Inicializacao DownloadService", inicioDownload);

    long inicioInstaller = PerformanceMonitor.iniciar();

    installerService = new InstallerService();

    PerformanceMonitor.finalizar("Inicializacao InstallerService", inicioInstaller);

    long inicioAdobe = PerformanceMonitor.iniciar();

    adobeAirService = new AdobeAirService();

    PerformanceMonitor.finalizar("Inicializacao AdobeAirService", inicioAdobe);
  }

  // ==========================================
  // CRIACAO DOS BOTOES
  // ==========================================

  private void criarBotoes() {

    long inicio = PerformanceMonitor.iniciar();

    for (Modulo modulo : manifest.modules()) {

      System.out.println("Nome: " + modulo.nome());

      Button button = new Button(modulo.nome() + "\nInstalar módulo");

      button.setPrefWidth(265);
      button.setPrefHeight(78);
      button.getStyleClass().add("module-button");

      button.setOnAction(event -> instalarModulo(modulo));

      botoesModulos.add(button);
      modules.getChildren().add(button);
    }

    PerformanceMonitor.finalizar("Criacao dos botoes", inicio);
  }

  // ==========================================
  // FLUXO DE INSTALACAO
  // ==========================================

  private void instalarModulo(Modulo modulo) {

    long inicioOperacao = PerformanceMonitor.iniciar();

    String url = manifest.baseUrl() + modulo.arquivo();

    alterarEstadoInterface(true);

    Task<Void> task =
        new Task<>() {

          @Override
          protected Void call() throws Exception {

            // 1. Validar plataforma

            long inicioPlataforma = PerformanceMonitor.iniciar();

            if (sistema != OperatingSystem.WINDOWS) {
              throw new IOException("Plataforma ainda nao homologada.");
            }

            PerformanceMonitor.finalizar("Validacao da plataforma", inicioPlataforma);

            // 2. Validar Adobe AIR

            long inicioAdobe = PerformanceMonitor.iniciar();

            updateMessage("Verificando Adobe AIR...");

            if (!adobeAirService.isAdobeAirInstalled()) {
              updateMessage("Instalando Adobe AIR...");
            }

            adobeAirService.garantirAdobeAirInstalado(installerService);

            PerformanceMonitor.finalizar("Validacao e preparacao Adobe AIR", inicioAdobe);

            // 3. Download do modulo

            long inicioDownload = PerformanceMonitor.iniciar();

            updateMessage("Baixando " + modulo.nome() + "...");

            Path arquivo = downloadService.download(url, modulo.arquivo());

            PerformanceMonitor.finalizar("Download " + modulo.nome(), inicioDownload);

            // 4. Acionar instalador

            long inicioInstalador = PerformanceMonitor.iniciar();

            updateMessage("Abrindo instalador: " + modulo.nome());

            installerService.instalarModulo(arquivo);

            PerformanceMonitor.finalizar("Acionamento do instalador", inicioInstalador);

            // 5. Tempo total da operacao

            PerformanceMonitor.finalizar("Tempo total ate acionamento " + modulo.nome(), inicioOperacao);

            return null;
          }
        };

    configurarTask(task, modulo);

    Thread thread = new Thread(task, "smt-install-" + modulo.id());

    thread.setDaemon(true);
    thread.start();
  }

  // ==========================================
  // GERENCIAMENTO DA TASK
  // ==========================================

  private void configurarTask(Task<Void> task, Modulo modulo) {

    status.textProperty().bind(task.messageProperty());

    task.setOnSucceeded(
        event -> {
          status.textProperty().unbind();

          status.setText("Instalador acionado: " + modulo.nome());

          alterarEstadoInterface(false);
        });

    task.setOnFailed(
        event -> {
          status.textProperty().unbind();
          status.setText("Falha no procedimento.");

          alterarEstadoInterface(false);

          Throwable erro = task.getException();

          erro.printStackTrace();

          exibirErro(erro.getMessage());
        });

    task.setOnCancelled(
        event -> {
          status.textProperty().unbind();
          status.setText("Procedimento cancelado.");

          alterarEstadoInterface(false);
        });
  }

  // ==========================================
  // CONTROLE DA INTERFACE
  // ==========================================

  private void alterarEstadoInterface(boolean executando) {

    botoesModulos.forEach(button -> button.setDisable(executando));

    progress.setVisible(executando);
  }

  // ==========================================
  // TRATAMENTO DE ERROS
  // ==========================================

  private void exibirErro(String mensagem) {

    Alert alert = new Alert(Alert.AlertType.ERROR);

    alert.setTitle("SMT Installer");
    alert.setHeaderText("Falha na instalacao");
    alert.setContentText(mensagem);

    alert.showAndWait();
  }
}
