package ma.immobilier.ejb;

import java.math.BigDecimal; import java.util.List;
import jakarta.annotation.security.PermitAll; import jakarta.ejb.Stateless; import jakarta.persistence.*;
import ma.immobilier.domain.*;

@Stateless
public class PublicationService {
  @PersistenceContext(unitName="immobilierPU") private EntityManager em;
  @jakarta.annotation.security.RolesAllowed("CLIENT")
  public List<DemandePublication> historique(Utilisateur client){
    if(client==null || client.getRole()!=Role.CLIENT || client.getId()==null)
      throw new SecurityException("Compte client requis");
    Long clientId=client.getId();
    Utilisateur actuel=em.find(Utilisateur.class,clientId);
    if(actuel==null || actuel.getRole()!=Role.CLIENT)
      throw new SecurityException("Compte client requis");
    return em.createQuery("select d from DemandePublication d where d.demandeur.id=:id order by d.id desc",DemandePublication.class)
      .setParameter("id",clientId).getResultList();
  }
  @jakarta.annotation.security.RolesAllowed("CLIENT") public void soumettre(Long userId,String type,String adresse,String ville,BigDecimal surface,BigDecimal loyer,BigDecimal charges,String image){
    if(em.find(Utilisateur.class,userId).getRole()!=Role.CLIENT) throw new SecurityException();
    Utilisateur u=em.find(Utilisateur.class,userId); if(u==null) throw new IllegalArgumentException("Utilisateur introuvable");
    if(!List.of("Appartement","Studio","Maison","Villa").contains(type)
       || adresse==null || adresse.isBlank() || adresse.length()>255 || ville==null || ville.isBlank() || ville.length()>80
       || (adresse+ville).matches("(?s).*[<>].*") || (adresse+ville).indexOf(34)>=0 || surface.signum()<=0 || loyer.signum()<=0 || charges.signum()<0)
      throw new IllegalArgumentException();
    DemandePublication d=DemandePublication.creer(u,type,adresse,ville,surface,loyer,charges,image.split(",")[0]);
    d.setGalerie(image);em.persist(d);
  }
  @jakarta.annotation.security.RolesAllowed("ADMIN") public List<DemandePublication> enAttente(){ return em.createQuery("select d from DemandePublication d where d.statut='EN_ATTENTE' order by d.id desc",DemandePublication.class).getResultList(); }
  @jakarta.annotation.security.RolesAllowed("ADMIN") public void approuver(Long demandeId,Long agentId){
    Utilisateur agent=em.find(Utilisateur.class,agentId); DemandePublication d=em.find(DemandePublication.class,demandeId,LockModeType.PESSIMISTIC_WRITE);
    if(agent==null || (agent.getRole()!=Role.ADMIN)) throw new SecurityException("Action réservée à l’administrateur");
    if(d==null || !"EN_ATTENTE".equals(d.getStatut())) throw new IllegalArgumentException("Demande invalide");
    em.persist(Bien.publier(d.getDemandeur(),d)); d.approuver();
  }
  @jakarta.annotation.security.RolesAllowed("ADMIN") public void refuser(Long demandeId,Long agentId,String motif){
    Utilisateur agent=em.find(Utilisateur.class,agentId); DemandePublication d=em.find(DemandePublication.class,demandeId,LockModeType.PESSIMISTIC_WRITE);
    if(agent==null || (agent.getRole()!=Role.ADMIN)) throw new SecurityException("Action réservée à l’administrateur");
    if(d==null || !"EN_ATTENTE".equals(d.getStatut()) || motif==null || motif.isBlank()) throw new IllegalArgumentException("Un motif de refus est obligatoire");
    d.refuser(motif.trim());
  }
}
