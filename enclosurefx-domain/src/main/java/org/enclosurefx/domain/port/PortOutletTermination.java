package org.enclosurefx.domain.port;

public sealed interface PortOutletTermination
    extends PortTermination
    permits FlaredTermination, FlushTermination, FreeTermination, UserDefinedTermination {

}
