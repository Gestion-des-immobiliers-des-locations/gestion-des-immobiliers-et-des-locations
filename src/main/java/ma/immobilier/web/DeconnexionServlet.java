package ma.immobilier.web;
import java.io.IOException; import jakarta.servlet.annotation.WebServlet; import jakarta.servlet.http.*;
@WebServlet("/deconnexion") public class DeconnexionServlet extends HttpServlet { @Override protected void doGet(HttpServletRequest q,HttpServletResponse r)throws IOException{ try{q.logout();}catch(jakarta.servlet.ServletException e){log("Déconnexion",e);} q.getSession().invalidate(); r.sendRedirect(q.getContextPath()+"/connexion"); } }
