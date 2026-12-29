package ma.immobilier.rmi;

import java.sql.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import ma.immobilier.config.DbConfig;
import ma.immobilier.ejb.MotsDePasse;

public final class LocationRmiServiceImpl implements LocationRmiService {
  private record Droit(long id,Instant fin){}
  private final Map<String,Droit> sessions=new ConcurrentHashMap<>();
  private Connection ouvrir() throws SQLException {
    return DriverManager.getConnection(DbConfig.URL,DbConfig.USER,DbConfig.PASSWORD);
  }
  public SessionRmi authentifier(String login,String mot) throws ServiceRmiException {
    try(Connection c=ouvrir();PreparedStatement ps=c.prepareStatement(
        "SELECT id,mot_de_passe FROM utilisateurs WHERE login=? AND actif=1 AND role='ADMIN'")){
      ps.setString(1,login);
      try(ResultSet rs=ps.executeQuery()){
        if(!rs.next() || mot==null || mot.length()>128 || !MotsDePasse.verifier(mot,rs.getString(2)))
          throw new ServiceRmiException("Authentification refusée");
        sessions.values().removeIf(d->d.fin().isBefore(Instant.now()));
        String jeton=UUID.randomUUID().toString();
        sessions.put(jeton,new Droit(rs.getLong(1),Instant.now().plusSeconds(60)));
        return new SessionRmi(jeton,login,"ADMIN");
      }
    }catch(SQLException ex){throw new ServiceRmiException("Connexion indisponible");}
  }
  @FunctionalInterface private interface Operation {
    long executer(Connection c) throws SQLException,ServiceRmiException;
  }
  private long transaction(String jeton,Operation travail)throws ServiceRmiException{
    Droit droit=jeton==null?null:sessions.remove(jeton);
    if(droit==null || !droit.fin().isAfter(Instant.now()))throw new ServiceRmiException("Session expirée");
    try(Connection c=ouvrir()){
      c.setAutoCommit(false);
      try(PreparedStatement ps=c.prepareStatement("SELECT id FROM utilisateurs WHERE id=? AND role='ADMIN' AND actif=1 FOR SHARE")){
        ps.setLong(1,droit.id());
        if(!ps.executeQuery().next())throw new ServiceRmiException("Accès refusé");
        long id=travail.executer(c);
        c.commit();
        System.out.println("COMMIT location "+id);
        return id;
      }catch(Exception e){
        c.rollback();
        System.out.println("ROLLBACK location");
        if(e instanceof ServiceRmiException erreur)throw erreur;
        throw new ServiceRmiException("Transaction annulée");
      }
    }catch(SQLException e){throw new ServiceRmiException("Erreur JDBC");}
  }
  public void terminer(String jeton,long id)throws ServiceRmiException{
    transaction(jeton,c->{
      try(PreparedStatement lire=c.prepareStatement("SELECT bien_id FROM locations WHERE id=? AND statut='ACTIVE' AND date_debut<=CURRENT_DATE FOR UPDATE");
          PreparedStatement fin=c.prepareStatement("UPDATE locations SET statut='TERMINEE',date_fin=LEAST(COALESCE(date_fin,CURRENT_DATE),CURRENT_DATE) WHERE id=?");
          PreparedStatement liberer=c.prepareStatement("UPDATE biens SET statut='DISPONIBLE' WHERE id=? AND statut='LOUE'")){
        lire.setLong(1,id);
        ResultSet rs=lire.executeQuery();
        if(!rs.next())throw new ServiceRmiException("Contrat non commencé ou déjà terminé");
        long bien=rs.getLong(1);
        fin.setLong(1,id);
        fin.executeUpdate();
        liberer.setLong(1,bien);
        if(liberer.executeUpdate()!=1)throw new ServiceRmiException("État du bien incompatible");
        return id;
      }
    });
  }
  public long creerLocation(String jeton,long bien,long client,LocalDate debut)throws ServiceRmiException{
    return transaction(jeton,c->{
      if(debut==null||debut.isBefore(LocalDate.now()))throw new ServiceRmiException("Date invalide");
      try(PreparedStatement verrou=c.prepareStatement("UPDATE biens SET statut='LOUE' WHERE id=? AND statut='DISPONIBLE' AND proprietaire_id<>?");
          PreparedStatement creation=c.prepareStatement("INSERT INTO locations(bien_id,locataire_id,date_debut,loyer_mensuel,statut) SELECT b.id,u.id,?,b.loyer_mensuel,'ACTIVE' FROM biens b JOIN utilisateurs u ON u.id=? WHERE b.id=? AND u.actif=1 AND u.role='CLIENT'",Statement.RETURN_GENERATED_KEYS);
          PreparedStatement autres=c.prepareStatement("UPDATE demandes_location SET statut='REFUSEE',motif_refus='Bien attribué' WHERE bien_id=? AND statut='EN_ATTENTE'")){
        verrou.setLong(1,bien);verrou.setLong(2,client);
        if(verrou.executeUpdate()!=1)throw new ServiceRmiException("Bien indisponible");
        creation.setObject(1,debut);creation.setLong(2,client);creation.setLong(3,bien);
        if(creation.executeUpdate()!=1)throw new ServiceRmiException("Client invalide");
        ResultSet ids=creation.getGeneratedKeys();
        if(!ids.next())throw new SQLException();
        autres.setLong(1,bien);autres.executeUpdate();
        return ids.getLong(1);
      }
    });
  }
}
