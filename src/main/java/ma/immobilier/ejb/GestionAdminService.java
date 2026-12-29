package ma.immobilier.ejb;

import java.math.BigDecimal; import java.time.LocalDate; import java.util.*;
import jakarta.annotation.security.PermitAll; import jakarta.ejb.Stateless; import jakarta.persistence.*;
import ma.immobilier.domain.*;

@Stateless
public class GestionAdminService {
 @PersistenceContext(unitName="immobilierPU") private EntityManager em;
 @jakarta.ejb.EJB private Paiements paiements;
 private void admin(Long id){Utilisateur u=em.find(Utilisateur.class,id);if(u==null||u.getRole()!=Role.ADMIN)throw new SecurityException("Administrateur requis");}
 @jakarta.annotation.security.RolesAllowed("ADMIN") public Map<String,Long> stats(Long adminId){admin(adminId);Map<String,Long> s=new LinkedHashMap<>();s.put("biens",em.createQuery("select count(b) from Bien b",Long.class).getSingleResult());s.put("disponibles",em.createQuery("select count(b) from Bien b where b.statut=:s",Long.class).setParameter("s",StatutBien.DISPONIBLE).getSingleResult());s.put("locations",em.createQuery("select count(l) from Location l where l.statut=:s",Long.class).setParameter("s",StatutLocation.ACTIVE).getSingleResult());s.put("demandes",em.createQuery("select count(d) from DemandeLocation d where d.statut='EN_ATTENTE'",Long.class).getSingleResult());return s;}
 @jakarta.annotation.security.RolesAllowed("ADMIN") public List<Utilisateur> utilisateurs(Long adminId){admin(adminId);return em.createQuery("select u from Utilisateur u order by u.id",Utilisateur.class).getResultList();}
 @jakarta.annotation.security.RolesAllowed("ADMIN") public List<Bien> biens(Long adminId){admin(adminId);return em.createQuery("select b from Bien b order by b.id desc",Bien.class).getResultList();}
 @jakarta.annotation.security.RolesAllowed("ADMIN") public Bien bien(Long adminId,Long id){admin(adminId);return em.find(Bien.class,id);}
 @jakarta.annotation.security.RolesAllowed("ADMIN") public List<Location> contrats(Long adminId){admin(adminId);return em.createQuery("select l from Location l order by l.id desc",Location.class).getResultList();}
 @jakarta.annotation.security.RolesAllowed("ADMIN") public List<Paiement> paiements(Long adminId){admin(adminId);return em.createQuery("select p from Paiement p order by p.id desc",Paiement.class).getResultList();}
 @jakarta.annotation.security.RolesAllowed("ADMIN") public void retirerBien(Long adminId,Long id){admin(adminId);Bien b=em.find(Bien.class,id);if(b==null||b.getStatut()!=StatutBien.DISPONIBLE)throw new IllegalArgumentException();
 b.setStatut(StatutBien.INACTIF);
 em.createQuery("update DemandeLocation d set d.statut='REFUSEE',d.motifRefus='Bien retiré du catalogue' where d.bien=:b and d.statut='EN_ATTENTE'").setParameter("b",b).executeUpdate();}
 @jakarta.annotation.security.RolesAllowed("ADMIN") public void ajouterBien(Long adminId,Long proprio,String ref,String adr,String ville,String type,BigDecimal surface,BigDecimal loyer,BigDecimal charges){admin(adminId);Utilisateur p=em.find(Utilisateur.class,proprio);if(p==null||p.getRole()!=Role.CLIENT)throw new IllegalArgumentException();em.persist(Bien.creerParAdmin(p,ref,adr,ville,type,surface,loyer,charges));}
 @jakarta.annotation.security.RolesAllowed("ADMIN") public void modifierBien(Long adminId,Long id,String adr,String ville,String type,BigDecimal surface,BigDecimal loyer,BigDecimal charges){admin(adminId);Bien b=em.find(Bien.class,id);if(b==null)throw new IllegalArgumentException();b.modifier(adr,ville,type,surface,loyer,charges);}
 @jakarta.annotation.security.RolesAllowed("ADMIN") public List<DemandeLocation> demandesLocation(Long agentId){Utilisateur a=em.find(Utilisateur.class,agentId);if(a==null||(a.getRole()!=Role.ADMIN))throw new SecurityException();return em.createQuery("select d from DemandeLocation d where d.statut='EN_ATTENTE' order by d.id desc",DemandeLocation.class).getResultList();}
 @jakarta.annotation.security.RolesAllowed("ADMIN") @jakarta.ejb.TransactionAttribute(jakarta.ejb.TransactionAttributeType.REQUIRED)
 public void traiterLocation(Long adminId,Long demandeId,boolean accepter,String motif){
   admin(adminId);
   Long bienId=em.createQuery("select d.bien.id from DemandeLocation d where d.id=:id",Long.class)
       .setParameter("id",demandeId).getSingleResult();
   Bien bien=em.find(Bien.class,bienId,LockModeType.PESSIMISTIC_WRITE);
   DemandeLocation d=em.find(DemandeLocation.class,demandeId,LockModeType.PESSIMISTIC_WRITE);
   if(!"EN_ATTENTE".equals(d.getStatut())) throw new IllegalStateException();
   if(!accepter){ d.refuser(motif); return; }
   if(bien.getStatut()!=StatutBien.DISPONIBLE || d.getDateDebut()==null || d.getDateDebut().isBefore(LocalDate.now())
      || d.getMontantSimule()==null || d.getMontantSimule().compareTo(DemandeLocation.prix(bien,d.getDateDebut(),d.getDateFin()))!=0)
       throw new IllegalStateException();
   Location contrat=Location.active(bien,d.getLocataire(),d.getDateDebut());
   contrat.setDateFin(d.getDateFin());em.persist(contrat);
   paiements.enregistrer(contrat.getId(),d.getMontantSimule(),"SIMULATION","DEMO-LOCATION-"+demandeId);
   bien.setStatut(StatutBien.LOUE);
   d.accepter();
   em.createQuery("update DemandeLocation d set d.statut='REFUSEE', d.motifRefus='Bien attribué à un autre client' where d.bien=:b and d.id<>:id and d.statut='EN_ATTENTE'")
       .setParameter("b",bien).setParameter("id",demandeId).executeUpdate();
 }
}
