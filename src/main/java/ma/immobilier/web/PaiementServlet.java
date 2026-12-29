package ma.immobilier.web;

import java.io.IOException; import java.math.BigDecimal;
import jakarta.ejb.EJB; import jakarta.servlet.*; import jakarta.servlet.annotation.WebServlet; import jakarta.servlet.http.*;
import ma.immobilier.ejb.Paiements;

@WebServlet("/paiements")
public class PaiementServlet extends HttpServlet {
  @EJB private Paiements paiements;
  @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException {
    if(!req.isUserInRole("ADMIN")){resp.sendError(403);return;} req.getRequestDispatcher("/WEB-INF/views/paiement.jsp").forward(req,resp); }
  @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException {
    if(!req.isUserInRole("ADMIN")){resp.sendError(403);return;}
    try { paiements.enregistrer(Long.parseLong(req.getParameter("locationId")),new BigDecimal(req.getParameter("montant")),req.getParameter("mode"),req.getParameter("reference")); req.setAttribute("succes","Paiement enregistré."); }
    catch(RuntimeException e){ req.setAttribute("erreur","Paiement refusé. Vérifiez le contrat, la référence et le montant."); }
    req.getRequestDispatcher("/WEB-INF/views/paiement.jsp").forward(req,resp);
  }
}
