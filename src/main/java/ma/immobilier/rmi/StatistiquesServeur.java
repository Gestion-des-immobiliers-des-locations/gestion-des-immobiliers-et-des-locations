package ma.immobilier.rmi;

import java.io.*;
import java.math.BigDecimal;
import java.net.*;
import java.nio.file.*;
import java.rmi.*;
import java.rmi.registry.*;
import java.rmi.server.*;
import java.sql.*;
import java.util.*;
import ma.immobilier.config.DbConfig;

public final class StatistiquesServeur implements StatistiquesRmi {
  private static final StatistiquesServeur SERVICE=new StatistiquesServeur();
  private static final LocationRmiServiceImpl LOCATIONS=new LocationRmiServiceImpl();
  private static Registry registre;
  private static String cle;

  @Override public Bilan consulter(String jeton) throws RemoteException {
    if(!cle.equals(jeton))throw new AccessException("Accès refusé");
    var stats=new LinkedHashMap<String,Long>();
    var revenus=new TreeMap<String,BigDecimal>();
    try(Connection c=DriverManager.getConnection(DbConfig.URL,DbConfig.USER,DbConfig.PASSWORD)){
      c.setReadOnly(true);
      c.setAutoCommit(false);
      try(Statement st=c.createStatement()){
        st.setQueryTimeout(5);
        try(ResultSet rs=st.executeQuery("""
            SELECT (SELECT COUNT(*) FROM biens),
                   (SELECT COUNT(*) FROM biens WHERE statut='DISPONIBLE'),
                   (SELECT COUNT(*) FROM locations WHERE statut='ACTIVE'),
                   (SELECT COUNT(*) FROM demandes_location WHERE statut='EN_ATTENTE')
            """)){
          rs.next();
          stats.put("biens",rs.getLong(1));
          stats.put("disponibles",rs.getLong(2));
          stats.put("locations",rs.getLong(3));
          stats.put("demandes",rs.getLong(4));
        }
        try(ResultSet rs=st.executeQuery("SELECT DATE_FORMAT(date_paiement,'%Y-%m'),SUM(montant) FROM paiements GROUP BY 1")){
          while(rs.next())revenus.put(rs.getString(1),rs.getBigDecimal(2));
        }
        c.commit();
      }catch(SQLException e){c.rollback();throw e;}
      System.out.println(java.time.LocalDateTime.now()+" : bilan envoyé à ImmoGestion");
      return new Bilan(stats,revenus);
    }catch(SQLException ex){
      System.err.println("Erreur MySQL "+ex.getErrorCode());
      throw new RemoteException("Calcul MySQL indisponible");
    }
  }

  public static void main(String[] args)throws Exception {
    System.setProperty("java.rmi.server.hostname","127.0.0.1");
    if(!Files.exists(CLE))Files.writeString(CLE,UUID.randomUUID().toString(),StandardOpenOption.CREATE_NEW);
    cle=StatistiquesRmi.jeton();
    if(cle.isBlank())throw new IOException("Clé locale vide");
    SERVICE.consulter(cle);
    RMIServerSocketFactory local=port->new ServerSocket(port,32,InetAddress.getByName("127.0.0.1"));
    registre=LocateRegistry.createRegistry(PORT,null,local);
    registre.rebind("LocationRmiService",UnicastRemoteObject.exportObject(LOCATIONS,0,null,local));
    registre.rebind(NOM,UnicastRemoteObject.exportObject(SERVICE,0,null,local));
    System.out.println("Statistiques RMI disponibles sur 127.0.0.1:"+PORT);
  }
}
