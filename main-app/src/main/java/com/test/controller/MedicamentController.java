package com.test.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.context.ApplicationContext;

import com.dirkfw.annotation.Controller;
import com.dirkfw.annotation.ObjectParam;
import com.dirkfw.annotation.RequestParam;
import com.dirkfw.annotation.SessionRequired;
import com.dirkfw.annotation.UrlMapping;
import com.dirkfw.exception.DfwException;
import com.dirkfw.mapping.ModelAndView;
import com.dirkfw.mapping.UrlHTTPMethod;
import com.dirkfw.session.DfwSession;
import com.test.form.MedicamentSaisie;
import com.test.model.Medecin;
import com.test.model.Medicament;
import com.test.model.Role;
import com.test.service.MedicamentService;
import com.test.view.Champ;
import com.test.view.Erreurs;
import com.test.view.MedicamentView;
import com.test.view.Pages;
import com.test.view.Saisie;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class MedicamentController {
    private MedicamentService service(ApplicationContext ctx) {
        return ctx.getBean("medicamentService", MedicamentService.class);
    }

    private Medicament findOr404(ApplicationContext ctx, Long id) {
        Medicament medicament = service(ctx).findById(id);
        if (medicament == null) {
            throw new DfwException(HttpServletResponse.SC_NOT_FOUND, "Médicament introuvable (id=" + id + ")");
        }
        return medicament;
    }

    @UrlMapping("/medicaments")
    public ModelAndView list(ApplicationContext ctx, DfwSession session,
                             HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (Pages.refuser(session, request, response)) return null;
        ModelAndView mv = Pages.view("medicament-list", ctx, session);
        mv.setAttribute("medicaments", service(ctx).findAll());
        return mv;
    }

    @UrlMapping("/medicaments/fiche")
    public ModelAndView fiche(@RequestParam(name = "id") Long id,
                              ApplicationContext ctx, DfwSession session,
                              HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (Pages.refuser(session, request, response)) return null;
        return fiche(ctx, session, findOr404(ctx, id), null);
    }

    @UrlMapping("/medicaments/new")
    public ModelAndView createForm(ApplicationContext ctx, DfwSession session,
                                   HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (Pages.refuser(session, request, response)) return null;
        return formulaire(ctx, session, new MedicamentSaisie(), null);
    }

    @UrlMapping("/medicaments/edit")
    public ModelAndView editForm(@RequestParam(name = "id") Long id,
                                 ApplicationContext ctx, DfwSession session,
                                 HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (Pages.refuser(session, request, response)) return null;
        Medicament m = findOr404(ctx, id);
        return formulaire(ctx, session, new MedicamentSaisie(m.getId(), m.getLibelle(),
                m.getType() == null ? null : m.getType().getId()), null);
    }

    @SessionRequired(value = Role.MEDECIN, type = Medecin.class)
    @UrlMapping(value = "/medicaments/save", httpMethod = UrlHTTPMethod.POST)
    public ModelAndView save(@ObjectParam(name = "medicament") MedicamentSaisie saisie,
                             ApplicationContext ctx, DfwSession session,
                             HttpServletRequest request, HttpServletResponse response) throws IOException {
        MedicamentService service = service(ctx);
        List<Champ> champs = MedicamentView.saisie(service.types());
        Saisie.nettoyer(saisie, champs);
        Erreurs erreurs = service.validate(saisie, Saisie.valider(saisie, champs));
        if (!erreurs.isEmpty()) return formulaire(ctx, session, saisie, erreurs);
        Medicament saved = service.save(saisie);
        response.sendRedirect(request.getContextPath() + "/medicaments/fiche?id=" + saved.getId());
        return null;
    }

    @SessionRequired(value = Role.MEDECIN, type = Medecin.class)
    @UrlMapping(value = "/medicaments/delete", httpMethod = UrlHTTPMethod.POST)
    public ModelAndView delete(@RequestParam(name = "id") Long id,
                               ApplicationContext ctx, DfwSession session,
                               HttpServletRequest request, HttpServletResponse response) throws IOException {
        Medicament medicament = findOr404(ctx, id);
        Erreurs erreurs = service(ctx).delete(id);
        if (!erreurs.isEmpty()) return fiche(ctx, session, medicament, erreurs);
        response.sendRedirect(request.getContextPath() + "/medicaments");
        return null;
    }

    private ModelAndView fiche(ApplicationContext ctx, DfwSession session, Medicament medicament, Erreurs erreurs) {
        ModelAndView mv = Pages.view("medicament-fiche", ctx, session);
        mv.setAttribute("medicament", medicament);
        mv.setAttribute("prescriptions", service(ctx).nombrePrescriptions(medicament.getId()));
        mv.setAttribute("erreurs", erreurs);
        return mv;
    }

    private ModelAndView formulaire(ApplicationContext ctx, DfwSession session, MedicamentSaisie saisie,
                                    Erreurs erreurs) {
        ModelAndView mv = Pages.view("medicament-form", ctx, session);
        mv.setAttribute("medicament", saisie);
        mv.setAttribute("champs", MedicamentView.saisie(service(ctx).types()));
        mv.setAttribute("erreurs", erreurs);
        return mv;
    }
}
