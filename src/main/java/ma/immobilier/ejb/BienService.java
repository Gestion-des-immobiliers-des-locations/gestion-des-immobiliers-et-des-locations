package ma.immobilier.ejb;

import java.util.List;
import jakarta.annotation.security.*; import jakarta.ejb.Stateless; import jakarta.persistence.*;
import ma.immobilier.domain.*;

@Stateless @DeclareRoles({"ADMIN","CLIENT"})
public class BienService {
  @PersistenceContext(unitName="immobilierPU") private EntityManager em;
  /* L'interface web contrôle la session pédagogique; les opérations d'administration restent protégées ci-dessous. */
  @PermitAll
  public List<Bien> disponibles(){ return em.createQuery("select b from Bien b where b.statut=:s order by b.ville", Bien.class).setParameter("s", StatutBien.DISPONIBLE).getResultList(); }
  @RolesAllowed({"ADMIN"}) public Bien trouver(Long id){ return em.find(Bien.class,id); }
  @PermitAll public Bien detailPublic(Long id){ return em.find(Bien.class,id); }
  @RolesAllowed({"ADMIN"}) public void ajouter(Bien b){ em.persist(b); }
}
