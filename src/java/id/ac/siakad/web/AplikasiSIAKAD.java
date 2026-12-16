package id.ac.siakad.web;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import java.io.IOException;

@WebServlet("/app")
public final class AplikasiSIAKAD extends Web {
    @Override
    protected void doGet(HttpServletRequest r, HttpServletResponse p)
            throws ServletException, IOException {
        tampil(r, p, "beranda");
    }
}
