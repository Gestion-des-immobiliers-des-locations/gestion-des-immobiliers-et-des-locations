package ma.immobilier.web;

import java.io.IOException; import jakarta.ejb.EJB; import jakarta.servlet.annotation.WebServlet; import jakarta.servlet.http.*;
import ma.immobilier.domain.*; import ma.immobilier.ejb.DemandeService;

@WebServlet("/demande-location")
public class DemandeLocationServlet extends HttpServlet {
  @EJB private DemandeService demandes;
  @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws IOException {
    Utilisateur user=(Utilisateur)req.getSession(true).getAttribute("utilisateur"); long bienId;
    try { bienId=Long.parseLong(req.getParameter("bienId")); } catch(NumberFormatException e){resp.sendError(400);return;}
    if(user==null){resp.sendRedirect(req.getContextPath()+"/connexion");return;}
    if(user.getRole()!=Role.CLIENT || req.getParameter("jeton")==null ||
       !req.getParameter("jeton").equals(req.getSession().getAttribute("jetonLocation"))){resp.sendError(403);return;}
    try {
      if(!"oui".equals(req.getParameter("simulation"))) throw new IllegalArgumentException();
      demandes.creer(bienId,user.getId(),java.time.LocalDate.parse(req.getParameter("debut")),
          java.time.LocalDate.parse(req.getParameter("fin")),new java.math.BigDecimal(req.getParameter("montant"))); resp.sendRedirect(req.getContextPath()+"/bien?id="+bienId+"&succes=1"); }
    catch(RuntimeException e){ resp.sendRedirect(req.getContextPath()+"/bien?id="+bienId+"&erreur=1"); }
  }
}
