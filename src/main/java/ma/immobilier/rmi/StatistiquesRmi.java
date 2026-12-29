package ma.immobilier.rmi;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.rmi.*;
import java.util.Map;

public interface StatistiquesRmi extends Remote {
  int PORT=1102;
  String NOM="Statistiques";
  Path CLE=Path.of(System.getProperty("user.home"),".immo-stats-token");
  static String jeton() throws IOException {return Files.readString(CLE).strip();}
  record Bilan(Map<String,Long> indicateurs, Map<String,BigDecimal> revenus) implements Serializable {}
  Bilan consulter(String jeton) throws RemoteException;
}
