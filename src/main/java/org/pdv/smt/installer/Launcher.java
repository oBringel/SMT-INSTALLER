package org.pdv.smt.installer;

import javafx.application.Application;

public class Launcher {
  public static final long INICIO = System.nanoTime();

  public static void main(String[] args) {
    Application.launch(InstallerApplication.class, args);
  }
}
