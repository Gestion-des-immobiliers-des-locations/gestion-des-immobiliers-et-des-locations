package ma.immobilier.rmi;

import java.rmi.Remote; import java.rmi.RemoteException; import java.time.LocalDate;
public interface LocationRmiService extends Remote {
  SessionRmi authentifier(String login, String motDePasse) throws RemoteException, ServiceRmiException;
  void terminer(String jeton,long id) throws RemoteException,ServiceRmiException;
  long creerLocation(String jeton, long bienId, long locataireId, LocalDate debut) throws RemoteException, ServiceRmiException;
}
