package ma.immobilier.ejb;

import java.time.LocalDate;
import jakarta.annotation.security.RolesAllowed; import jakarta.ejb.*; import jakarta.persistence.*;
import ma.immobilier.domain.*;

@Stateless
public class LocationService {
  @PersistenceContext(unitName="immobilierPU") private EntityManager em;
  @TransactionAttribute(TransactionAttributeType.REQUIRED) @RolesAllowed({"ADMIN"})
  public Location creer(Long bienId, Long locataireId, LocalDate debut){
    Bien b=em.find(Bien.class,bienId,LockModeType.PESSIMISTIC_WRITE); Utilisateur l=em.find(Utilisateur.class,locataireId);
    if(b==null || l==null || b.getStatut()!=StatutBien.DISPONIBLE) throw new IllegalStateException("Bien ou locataire invalide");
    Location location=Location.active(b,l,debut); em.persist(location); b.setStatut(StatutBien.LOUE); return location;
  }
}
