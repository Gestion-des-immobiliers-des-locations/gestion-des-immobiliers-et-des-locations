package ma.immobilier.ejb;

import jakarta.annotation.security.PermitAll; import jakarta.ejb.Stateless; import jakarta.persistence.*;
import ma.immobilier.domain.*;

@Stateless
public class DemandeService {
  @PersistenceContext(unitName="immobilierPU") private EntityManager em;
  @jakarta.annotation.security.RolesAllowed("CLIENT")
  public void creer(Long bienId, Long locataireId, java.time.LocalDate debut, java.time.LocalDate fin, java.math.BigDecimal montant){
    Bien bien=em.find(Bien.class,bienId,LockModeType.PESSIMISTIC_WRITE); Utilisateur locataire=em.find(Utilisateur.class,locataireId);
    if(bien==null || locataire==null || bien.getStatut()!=StatutBien.DISPONIBLE) throw new IllegalArgumentException("Ce bien n'est plus disponible.");
    if(locataire.getRole()!=Role.CLIENT || locataireId.equals(bien.getProprietaireId())) throw new IllegalArgumentException("Location impossible pour ce compte.");
    if(fin==null || debut.isBefore(java.time.LocalDate.now()) || debut.getYear()>9999 || montant.signum()<=0
        || montant.compareTo(DemandeLocation.prix(bien,debut,fin))!=0) throw new IllegalArgumentException();
    Long nb=em.createQuery("select count(d) from DemandeLocation d where d.bien=:b and d.locataire=:u and d.statut='EN_ATTENTE'",Long.class)
        .setParameter("b",bien).setParameter("u",locataire).getSingleResult();
    if(nb>0) throw new IllegalStateException();
    em.persist(DemandeLocation.creer(bien,locataire,debut,fin));
  }
  @jakarta.annotation.security.RolesAllowed("CLIENT")
  public java.util.List<DemandeLocation> historique(Long clientId){
    return em.createQuery("select d from DemandeLocation d join fetch d.bien where d.locataire.id=:client order by d.dateDemande desc, d.id desc", DemandeLocation.class)
        .setParameter("client",clientId).getResultList();
  }
}
