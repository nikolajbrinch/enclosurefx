package org.enclosurefx.domain.port;

public sealed interface PortInletTermination
    extends PortTermination
    permits FlaredTermination, FlushTermination, FreeTermination, UserDefinedTermination, WallAdjacentTermination {

}
