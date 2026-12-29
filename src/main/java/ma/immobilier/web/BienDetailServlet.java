package ma.immobilier.web;

import java.io.IOException; import jakarta.ejb.EJB; import jakarta.servlet.*; import jakarta.servlet.annotation.WebServlet; import jakarta.servlet.http.*;
import ma.immobilier.domain.Bien; import ma.immobilier.ejb.BienService;

@WebServlet("/bien")
public class BienDetailServlet extends HttpServlet {
  @EJB private BienService biens;
  @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException {
    try { Bien bien=biens.detailPublic(Long.parseLong(req.getParameter("id"))); if(bien==null){resp.sendError(404);return;} req.setAttribute("bien",bien);
      req.setAttribute("aujourdhui",java.time.LocalDate.now());
      if(req.getSession().getAttribute("jetonLocation")==null)
        req.getSession().setAttribute("jetonLocation",java.util.UUID.randomUUID().toString()); req.getRequestDispatcher("/WEB-INF/views/bien-detail.jsp").forward(req,resp); }
    catch(NumberFormatException e){ resp.sendError(404); }
  }
}
