package ma.immobilier.web;

import java.io.*; import jakarta.ejb.EJB; import jakarta.servlet.*; import jakarta.servlet.annotation.WebServlet; import jakarta.servlet.http.*;
import ma.immobilier.domain.*; import ma.immobilier.ejb.GestionAdminService;

@WebServlet("/demandes-location")
public class TraitementLocationServlet extends HttpServlet {
 @EJB private GestionAdminService gestion;
 private Utilisateur agent(HttpServletRequest r){return r.getSession(false)==null?null:(Utilisateur)r.getSession(false).getAttribute("utilisateur");}
 @Override protected void doGet(HttpServletRequest q,HttpServletResponse r)throws ServletException,IOException{Utilisateur a=agent(q);if(a==null||(a.getRole()!=Role.ADMIN)){r.sendError(403);return;}if(q.getSession().getAttribute("jetonAdmin")==null) q.getSession().setAttribute("jetonAdmin",java.util.UUID.randomUUID().toString());q.setAttribute("demandes",gestion.demandesLocation(a.getId()));q.getRequestDispatcher("/WEB-INF/views/demandes-location.jsp").forward(q,r);}
 @Override protected void doPost(HttpServletRequest q,HttpServletResponse r)throws IOException{
   Utilisateur a=agent(q);
   if(a==null || a.getRole()!=Role.ADMIN || q.getParameter("jeton")==null ||
      !q.getParameter("jeton").equals(q.getSession().getAttribute("jetonAdmin"))){r.sendError(403);return;}
   String action=q.getParameter("action");
   if(!"accepter".equals(action) && !"refuser".equals(action)){r.sendError(400);return;}
   String url=q.getContextPath()+"/demandes-location";
   try{gestion.traiterLocation(a.getId(),Long.parseLong(q.getParameter("demandeId")),"accepter".equals(action),q.getParameter("motif"));}
   catch(RuntimeException ex){r.sendRedirect(url+"?erreur=1");return;}
   r.sendRedirect(url+"?traitee=1");
 }
}
