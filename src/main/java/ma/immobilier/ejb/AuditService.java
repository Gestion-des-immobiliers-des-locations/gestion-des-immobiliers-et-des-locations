package ma.immobilier.ejb;

import jakarta.ejb.*; import jakarta.persistence.EntityManager; import jakarta.persistence.PersistenceContext;

@jakarta.annotation.security.RolesAllowed("ADMIN")
@Stateless
public class AuditService implements Journal {
  @PersistenceContext(unitName="immobilierPU") private EntityManager em;
  @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
  public void journaliser(String action, String details){ em.createNativeQuery("insert into journal_audit(action,details) values (?,?)").setParameter(1,action).setParameter(2,details).executeUpdate(); }
}
