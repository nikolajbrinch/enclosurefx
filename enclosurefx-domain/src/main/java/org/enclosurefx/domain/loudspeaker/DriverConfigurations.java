package org.enclosurefx.domain.loudspeaker;

public final class DriverConfigurations {

  private DriverConfigurations() {
  }

  public static SingleDriver single() {
    return new SingleDriver();
  }

  public static SeriesDrivers series(int count) {
    return new SeriesDrivers(count, single());
  }

  public static SeriesDrivers series(int count, DriverConfiguration configuration) {
    return new SeriesDrivers(count, configuration);
  }

  public static ParallelDrivers parallel(int count) {
    return new ParallelDrivers(count, single());
  }

  public static ParallelDrivers parallel(int count, DriverConfiguration configuration) {
    return new ParallelDrivers(count, configuration);
  }
}
