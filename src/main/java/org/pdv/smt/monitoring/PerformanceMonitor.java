package org.pdv.smt.monitoring;

public final class PerformanceMonitor {

  private PerformanceMonitor() {}

  public static long iniciar() {
    return System.nanoTime();
  }

  public static void finalizar(String operacao, long inicio) {

    double tempoMs = (System.nanoTime() - inicio) / 1_000_000.0;

    System.out.printf("[PERFORMANCE] %s: %.2f ms%n", operacao, tempoMs);
  }
}
