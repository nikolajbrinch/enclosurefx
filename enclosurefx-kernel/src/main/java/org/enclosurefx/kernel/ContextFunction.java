package org.enclosurefx.kernel;

@FunctionalInterface
public interface ContextFunction<A, T> {

  T apply(TaskContext context, A value) throws Exception;
}
