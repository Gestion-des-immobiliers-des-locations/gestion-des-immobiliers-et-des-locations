package ma.immobilier.web;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.security.enterprise.AuthenticationStatus;
import jakarta.security.enterprise.authentication.mechanism.http.*;
import jakarta.servlet.http.*;
import ma.immobilier.domain.Utilisateur;
import java.util.Set;

@ApplicationScoped
public class IdentiteWeb implements HttpAuthenticationMechanism {
  @Override public AuthenticationStatus validateRequest(HttpServletRequest q,HttpServletResponse r,HttpMessageContext context){
    HttpSession session=q.getSession(false);
    Utilisateur u=session==null?null:(Utilisateur)session.getAttribute("utilisateur");
    if(u==null || !u.isActif())return context.doNothing();
    return context.notifyContainerAboutLogin(u.getLogin(),Set.of(u.getRole().name()));
  }
}
