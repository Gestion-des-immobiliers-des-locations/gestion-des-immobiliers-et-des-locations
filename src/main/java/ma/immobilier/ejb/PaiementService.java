package ma.immobilier.ejb;

import java.math.BigDecimal;
import jakarta.annotation.security.*; import jakarta.ejb.*; import jakarta.inject.Inject; import jakarta.persistence.*;
import ma.immobilier.domain.*;

@Stateless
public class PaiementService implements Paiements {
  @PersistenceContext(unitName="immobilierPU") private EntityManager em;
  @EJB private Journal audit;
  @TransactionAttribute(TransactionAttributeType.REQUIRED) @jakarta.annotation.security.RolesAllowed("ADMIN")
  public void enregistrer(Long locationId, BigDecimal montant, String mode, String reference){
    Location location=em.find(Location.class,locationId);
    if(location==null || location.getStatut()!=StatutLocation.ACTIVE || montant==null || montant.signum()<=0) throw new IllegalArgumentException("Paiement invalide");
    audit.journaliser("TENTATIVE_PAIEMENT","Location "+locationId+" / "+reference);
    em.persist(Paiement.of(location,montant,mode,reference));
    em.flush();
  }
}
