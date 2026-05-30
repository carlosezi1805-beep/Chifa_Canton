/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package Controllers;

import Dao.ClienteDaoImpl;
import Dao.UsuarioDaoImpl;
import Interface.ICliente;
import Interface.IUsuario;
import Model.Cliente;
import Model.Usuario;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 *
 * @author USER
 */
@WebServlet(name = "AuthController", urlPatterns = {"/AuthController"})
public class AuthController extends HttpServlet {

    private final IUsuario uDao = new UsuarioDaoImpl();
    private final ICliente cDao = new ClienteDaoImpl();

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet AuthController</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet AuthController at " + request.getContextPath() + "</h1>");
            out.println("</body>");
            out.println("</html>");
        }
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        //Forma de recoger datos de la vista
        String action = request.getParameter("action");
        JsonObject jsonResponse = new JsonObject();

        Gson gson = new Gson();
        try (PrintWriter out = response.getWriter()) {

            if (action.equals("validar")) {
                String user = request.getParameter("usuario");
                String passw = request.getParameter("password");

                //variable local
                Usuario us = uDao.validarLogin(user, passw);

                if (us != null && us.getUsuario() != null) {
                    HttpSession sesion = request.getSession(true);
                    sesion.setAttribute("usuario", us);
                    sesion.setAttribute("idUsuario", us.getIdUsuario());
                    sesion.setAttribute("rol", us.getRol());
                    sesion.setAttribute("nombresCompletos", us.getNombresCompletos());

                    jsonResponse.addProperty("succes", true);
                    jsonResponse.addProperty("message", "Inicio de Sesion exitoso");
                    jsonResponse.add("userData", gson.toJsonTree(us));
                } else {
                    jsonResponse.addProperty("succes", false);
                    jsonResponse.addProperty("message", "Usuario o contraseña incorrecta");
                }
                out.print(jsonResponse.toString());

            } else if (action.equals("register")) {
                Cliente c = new Cliente();

                c.setTipoDocumento(request.getParameter("tipoDocumento"));
                c.setNumeroDocumento(request.getParameter("numeroDocumento"));
                c.setNombresCompletos(request.getParameter("nombresCompletos"));
                c.setEmail(request.getParameter("email"));
                c.setDireccion(request.getParameter("direccion"));
                c.setTelefono(request.getParameter("telefono"));

                boolean resultado = cDao.insert(c);

                jsonResponse.addProperty("succes", resultado);
                jsonResponse.addProperty("message", resultado ? "Registro Sucess" : "Error de registro");
                out.print(jsonResponse.toString());

            } else if (action.equals("Salir")) {
                HttpSession session = request.getSession(false);
                if (session != null) {
                    session.invalidate();
                }
                jsonResponse.addProperty("succes", true);
                jsonResponse.addProperty("message", "Sesion cerrada");
                out.print(jsonResponse.toString());

            }

        } catch (Exception e) {
            response.setStatus(500);
            jsonResponse.addProperty("succes", false);
            jsonResponse.addProperty("mesage", "Error" + e.getMessage());
            response.getWriter().print(jsonResponse.toString());
        }

    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
