package ma.immobilier.web;

import java.io.IOException; import jakarta.ejb.EJB; import jakarta.servlet.*; import jakarta.servlet.annotation.WebServlet; import jakarta.servlet.http.*;
import ma.immobilier.domain.*; import ma.immobilier.ejb.PublicationService;

@WebServlet("/demandes-publication")
public class DemandesPublicationServlet extends HttpServlet {
  @EJB private PublicationService publications;
  private Utilisateur agent(HttpServletRequest r){return r.getSession(false)==null?null:(Utilisateur)r.getSession(false).getAttribute("utilisateur");}
  @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException { Utilisateur u=agent(req);if(u==null||(u.getRole()!=Role.ADMIN)){resp.sendError(403);return;}req.setAttribute("demandes",publications.enAttente());req.getRequestDispatcher("/WEB-INF/views/demandes-publication.jsp").forward(req,resp); }
  @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws IOException {
    Utilisateur u=agent(req);
    if(u==null||u.getRole()!=Role.ADMIN){resp.sendError(403);return;}
    req.setCharacterEncoding("UTF-8");
    String path=req.getContextPath()+"/demandes-publication";
    try {
      Long id=Long.parseLong(req.getParameter("demandeId"));
      String motif=req.getParameter("motif");
      if("refuser".equals(req.getParameter("action"))){
        if(motif==null || motif.isBlank() || motif.length()>255){resp.sendRedirect(path+"?motif=1");return;}
        publications.refuser(id,u.getId(),motif);
      } else if("approuver".equals(req.getParameter("action"))) publications.approuver(id,u.getId());
      else {resp.sendError(400);return;}
    } catch(RuntimeException e){resp.sendRedirect(path+"?erreur=1");return;}
    resp.sendRedirect(path+"?traitee=1");
  }
}
