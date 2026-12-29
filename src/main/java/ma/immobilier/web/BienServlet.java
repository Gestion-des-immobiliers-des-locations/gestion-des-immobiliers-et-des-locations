package ma.immobilier.web;

import java.io.IOException; import jakarta.ejb.EJB; import jakarta.servlet.*; import jakarta.servlet.annotation.WebServlet; import jakarta.servlet.http.*;
import ma.immobilier.ejb.BienService;

@WebServlet("/biens")
public class BienServlet extends HttpServlet {
  @EJB private BienService biens;
  @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException {
    if(req.getSession(false)==null || req.getSession(false).getAttribute("utilisateur")==null){resp.sendRedirect(req.getContextPath()+"/connexion");return;}
    resp.sendRedirect(req.getContextPath()+"/accueil");
  }
}
