package com.test.view;

import org.springframework.context.ApplicationContext;

import com.dirkfw.mapping.ModelAndView;
import com.dirkfw.session.DfwSession;
import com.test.controller.AuthController;
import com.test.model.Role;
import com.test.model.Utilisateur;
import com.test.service.MenuService;

public final class Pages {

    private Pages() {}

    public static ModelAndView view(String name, ApplicationContext ctx, DfwSession session) {
        Utilisateur user = session.getAttribute(AuthController.SESSION_USER, Utilisateur.class);
        Object role = session.getAttribute(AuthController.SESSION_ROLE);
        String codeRole = role == null ? null : role.toString();

        ModelAndView mv = new ModelAndView(name);
        mv.setAttribute("currentUser", user);
        mv.setAttribute("isMedecin", Role.MEDECIN.equals(codeRole));
        mv.setAttribute("menus", ctx.getBean("menuService", MenuService.class)
                .arbre(codeRole, user == null ? null : user.getId()));
        return mv;
    }
}
