package org.enclosurefx.kernel;

@FunctionalInterface
public interface ContextBiFunction<A, B, T> {

  T apply(TaskContext context, A first, B second) throws Exception;
}
