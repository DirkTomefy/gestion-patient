package com.test.controller;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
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
import com.test.form.ConsultationSaisie;
import com.test.form.LigneSaisie;
import com.test.form.MesureSaisie;
import com.test.model.Consultation;
import com.test.model.Medecin;
import com.test.model.Patient;
import com.test.model.Role;
import com.test.service.ConsultationService;
import com.test.service.PatientService;
import com.test.view.ConsultationView;
import com.test.view.Erreurs;
import com.test.view.Pages;
import com.test.view.Saisie;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class ConsultationController {
    private ConsultationService service(ApplicationContext ctx) {
        return ctx.getBean("consultationService", ConsultationService.class);
    }

    @UrlMapping("/consultations")
    public ModelAndView list(ApplicationContext ctx, DfwSession session,
                             HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (Pages.refuser(session, request, response)) return null;
        ModelAndView mv = Pages.view("consultation-list", ctx, session);
        mv.setAttribute("consultations", service(ctx).findAll());
        return mv;
    }

    @UrlMapping("/consultations/fiche")
    public ModelAndView fiche(@RequestParam(name = "id") Long id,
                              ApplicationContext ctx, DfwSession session,
                              HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (Pages.refuser(session, request, response)) return null;
        Consultation consultation = service(ctx).findById(id);
        if (consultation == null) {
            throw new DfwException(HttpServletResponse.SC_NOT_FOUND, "Consultation introuvable (id=" + id + ")");
        }
        ModelAndView mv = Pages.view("consultation-fiche", ctx, session);
        mv.setAttribute("consultation", consultation);
        return mv;
    }

    @UrlMapping("/patients/consultations")
    public ModelAndView parPatient(@RequestParam(name = "id") Long id,
                                   ApplicationContext ctx, DfwSession session,
                                   HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (Pages.refuser(session, request, response)) return null;
        Patient patient = ctx.getBean("patientService", PatientService.class).findById(id);
        if (patient == null) {
            throw new DfwException(HttpServletResponse.SC_NOT_FOUND, "Patient introuvable (id=" + id + ")");
        }
        ModelAndView mv = Pages.view("patient-consultations", ctx, session);
        mv.setAttribute("patient", patient);
        mv.setAttribute("consultations", service(ctx).findByPatient(id));
        return mv;
    }

    @UrlMapping("/consultations/new")
    public ModelAndView createForm(@RequestParam(name = "patientId", isRequired = false) Long patientId,
                                   ApplicationContext ctx, DfwSession session,
                                   HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (Pages.refuser(session, request, response)) return null;
        ConsultationSaisie saisie = new ConsultationSaisie();
        saisie.setPatientId(patientId);
        saisie.setDateHeure(LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES));
        List<LigneSaisie> lignes = new ArrayList<>();
        lignes.add(new LigneSaisie());
        return formulaire(ctx, session, saisie, null, lignes, null);
    }

    @SessionRequired(value = Role.MEDECIN, type = Medecin.class)
    @UrlMapping(value = "/consultations/save", httpMethod = UrlHTTPMethod.POST)
    public ModelAndView save(
            @ObjectParam(name = "consultation") ConsultationSaisie saisie,
            @ObjectParam(name = "mesures") List<MesureSaisie> mesures,
            @ObjectParam(name = "lignes") List<LigneSaisie> lignes,
            ApplicationContext ctx,
            DfwSession session,
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        ConsultationService service = service(ctx);
        Erreurs erreurs = service.validate(saisie, mesures, lignes,
                Saisie.valider(saisie, ConsultationView.saisie(service.patients(), service.etablissements())));
        if (!erreurs.isEmpty()) {
            if (lignes.isEmpty()) lignes.add(new LigneSaisie());
            return formulaire(ctx, session, saisie, mesures, lignes, erreurs);
        }
        Medecin medecin = session.getAttribute(AuthController.SESSION_USER, Medecin.class);
        Consultation saved = service.save(saisie, mesures, lignes, medecin.getId());
        response.sendRedirect(request.getContextPath() + "/consultations/fiche?id=" + saved.getId());
        return null;
    }

    private ModelAndView formulaire(ApplicationContext ctx, DfwSession session, ConsultationSaisie saisie,
                                    List<MesureSaisie> mesures, List<LigneSaisie> lignes, Erreurs erreurs) {
        ConsultationService service = service(ctx);
        ModelAndView mv = Pages.view("consultation-form", ctx, session);
        mv.setAttribute("saisie", saisie);
        mv.setAttribute("parametres", service.parametres());
        mv.setAttribute("mesures", mesures);
        mv.setAttribute("lignes", lignes);
        mv.setAttribute("champs", ConsultationView.saisie(service.patients(), service.etablissements()));
        mv.setAttribute("medicaments", service.medicaments());
        mv.setAttribute("erreurs", erreurs);
        return mv;
    }
}
