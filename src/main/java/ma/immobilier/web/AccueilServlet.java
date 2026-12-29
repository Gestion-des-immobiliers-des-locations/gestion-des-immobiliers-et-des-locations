package ma.immobilier.web;

import java.io.IOException; import jakarta.ejb.EJB; import jakarta.servlet.*; import jakarta.servlet.annotation.WebServlet; import jakarta.servlet.http.*;
import ma.immobilier.ejb.BienService;

@WebServlet("/accueil")
public class AccueilServlet extends HttpServlet {
  @EJB private BienService biens;
  @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException { req.setAttribute("biens",biens.disponibles()); req.getRequestDispatcher("/WEB-INF/views/accueil.jsp").forward(req,resp); }
}
