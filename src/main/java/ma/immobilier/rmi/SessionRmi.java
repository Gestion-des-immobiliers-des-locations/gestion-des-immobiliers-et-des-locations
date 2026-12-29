package ma.immobilier.rmi;

import java.io.Serializable;
public record SessionRmi(String jeton, String login, String role) implements Serializable { private static final long serialVersionUID=1L; }
