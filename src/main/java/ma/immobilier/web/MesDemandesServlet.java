package ma.immobilier.web;

import java.io.IOException;
import jakarta.ejb.EJB;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import ma.immobilier.domain.*;
import ma.immobilier.ejb.DemandeService;

@WebServlet("/mes-demandes")
public class MesDemandesServlet extends HttpServlet {
  @EJB private DemandeService demandes;

  @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)
      throws ServletException, IOException {
    resp.setHeader("Cache-Control","no-store");
    HttpSession session=req.getSession(false);
    Utilisateur client=session==null?null:(Utilisateur)session.getAttribute("utilisateur");
    if(client==null){resp.sendRedirect(req.getContextPath()+"/connexion");return;}
    if(client.getRole()!=Role.CLIENT){resp.sendError(403);return;}
    req.setAttribute("demandes",demandes.historique(client.getId()));
    req.getRequestDispatcher("/WEB-INF/views/mes-demandes.jsp").forward(req,resp);
  }
}
