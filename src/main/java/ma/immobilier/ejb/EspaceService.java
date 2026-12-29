package ma.immobilier.ejb;

import jakarta.ejb.Stateless;
import jakarta.persistence.*;
import java.util.*;
import ma.immobilier.domain.*;

@jakarta.annotation.security.RolesAllowed({"ADMIN","CLIENT"})
@Stateless
public class EspaceService {
  @PersistenceContext(unitName="immobilierPU") private EntityManager em;

  public Utilisateur compte(Long id){return em.find(Utilisateur.class,id);}
  private void verifier(Long id, Role role){
    Utilisateur u=compte(id);
    if(u==null || !u.isActif() || u.getRole()!=role)throw new SecurityException();
  }
  @jakarta.annotation.security.RolesAllowed("CLIENT")
  public void profil(Long id,String nom,String email,String actuel,String nouveau){
    verifier(id,Role.CLIENT);
    Utilisateur u=compte(id);
    if(nom.isBlank() || nom.length()>120 || nom.matches("(?s).*[<>].*") ||
       email.length()>120 || !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+") ||
       !MotsDePasse.verifier(actuel,u.getMotDePasse()) ||
       (!nouveau.isEmpty() && (nouveau.isBlank() || nouveau.length()<8 || nouveau.length()>128)))
       throw new IllegalArgumentException();
    u.modifier(nom,email,nouveau.isEmpty()?null:MotsDePasse.encoder(nouveau));
    em.flush();
  }
  @jakarta.annotation.security.RolesAllowed("CLIENT")
  public List<Long> favoris(Long id){
    verifier(id,Role.CLIENT);
    List<?> ids=em.createNativeQuery("SELECT bien_id FROM favoris WHERE client_id=?1").setParameter(1,id).getResultList();
    return ids.stream().map(n->((Number)n).longValue()).toList();
  }
  @jakarta.annotation.security.RolesAllowed("CLIENT")
  public List<Location> contrats(Long id){
    verifier(id,Role.CLIENT);
    return em.createQuery("select l from Location l where l.locataire.id=:id order by l.id desc",Location.class).setParameter("id",id).getResultList();
  }
  @jakarta.annotation.security.RolesAllowed("CLIENT")
  public List<Paiement> paiements(Long id){
    verifier(id,Role.CLIENT);
    return em.createQuery("select p from Paiement p where p.location.locataire.id=:id order by p.id desc",Paiement.class).setParameter("id",id).getResultList();
  }
  public void agir(Long id,String action,Long cible){
    if(Set.of("suspendre","reactiver").contains(action)){
      verifier(id,Role.ADMIN);
      {
        Utilisateur client=compte(cible);
        if(client.getRole()!=Role.CLIENT) throw new IllegalArgumentException();
        client.setActif(action.equals("reactiver"));
      }
      return;
    }
    verifier(id,Role.CLIENT);
    switch(action){
      case "annuler" -> {
        DemandeLocation d=em.find(DemandeLocation.class,cible,LockModeType.PESSIMISTIC_WRITE);
        if(!d.getLocataire().getId().equals(id)||!"EN_ATTENTE".equals(d.getStatut()))throw new IllegalArgumentException();
        d.annuler();
      }
      case "ajouter","enlever" -> {
        String sql=action.equals("ajouter")?"INSERT INTO favoris(client_id,bien_id) VALUES (?1,?2)":
           "DELETE FROM favoris WHERE client_id=?1 AND bien_id=?2";
        em.createNativeQuery(sql).setParameter(1,id).setParameter(2,cible).executeUpdate();
      }
      default -> throw new IllegalArgumentException();
    }
  }
}
