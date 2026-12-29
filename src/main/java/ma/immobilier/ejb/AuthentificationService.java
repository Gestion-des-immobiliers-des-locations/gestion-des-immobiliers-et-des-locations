package ma.immobilier.ejb;

import jakarta.ejb.Stateless; import jakarta.persistence.*;
import ma.immobilier.domain.Utilisateur;

@Stateless
public class AuthentificationService {
  @PersistenceContext(unitName="immobilierPU") private EntityManager em;

  public boolean inscrire(String nom,String login,String email,String password){
    Long count=em.createQuery("select count(u) from Utilisateur u where u.login=:l or u.email=:e",Long.class)
        .setParameter("l",login).setParameter("e",email).getSingleResult();
    if(count>0) return false;
    em.persist(Utilisateur.client(nom,login,email,MotsDePasse.encoder(password)));
    return true;
  }

  public Utilisateur verifier(String login,String password){
    if(login==null || password==null) return null;
    Utilisateur u=em.createQuery("select u from Utilisateur u where u.login=:l",Utilisateur.class)
        .setParameter("l",login.trim()).getResultStream().findFirst().orElse(null);
    if(u==null) return null;
    String stored=u.getMotDePasse();
    // Les comptes de démonstration historiques utilisent encore un mot de passe en clair.
    boolean ok=MotsDePasse.verifier(password,stored);
    if(ok && u.isActif() && !stored.startsWith("PBKDF2"))u.modifier(u.getNomComplet(),u.getEmail(),MotsDePasse.encoder(password));
    return ok && u.isActif() ? u : null;
  }
}
