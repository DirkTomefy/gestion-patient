package com.test.controller;

import java.io.IOException;

import org.springframework.context.ApplicationContext;

import com.dirkfw.annotation.Controller;
import com.dirkfw.annotation.RequestParam;
import com.dirkfw.annotation.UrlMapping;
import com.dirkfw.mapping.ModelAndView;
import com.dirkfw.mapping.UrlHTTPMethod;
import com.dirkfw.session.DfwSession;
import com.test.model.Medecin;
import com.test.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class AuthController {
    public static final String SESSION_USER = "user";
    public static final String SESSION_ROLE = "role";

    private AuthService authService(ApplicationContext ctx) {
        return ctx.getBean("authService", AuthService.class);
    }

    @UrlMapping("/login")
    public ModelAndView loginPage(DfwSession session, HttpServletRequest request,
                                  HttpServletResponse response) throws IOException {
        if (session.getAttribute(SESSION_USER) != null) {
            response.sendRedirect(request.getContextPath() + "/patients");
            return null;
        }
        return new ModelAndView("login");
    }

    @UrlMapping(value = "/login", httpMethod = UrlHTTPMethod.POST)
    public ModelAndView login(
            @RequestParam(name = "login", isRequired = false) String login,
            @RequestParam(name = "motDePasse", isRequired = false) String motDePasse,
            ApplicationContext ctx,
            DfwSession session,
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        Medecin medecin = authService(ctx).authenticateMedecin(login, motDePasse);
        if (medecin == null) {
            ModelAndView mv = new ModelAndView("login");
            mv.setAttribute("error", "Login ou mot de passe incorrect.");
            mv.setAttribute("login", login);
            return mv;
        }

        session.setAttribute(SESSION_USER, medecin);
        session.setAttribute(SESSION_ROLE, medecin.getRole().getCode());

        response.sendRedirect(request.getContextPath() + "/patients");
        return null;
    }

    @UrlMapping("/logout")
    public ModelAndView logout(DfwSession session,
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        session.removeAttribute(SESSION_USER);
        session.removeAttribute(SESSION_ROLE);
        response.sendRedirect(request.getContextPath() + "/login");
        return null;
    }
}
