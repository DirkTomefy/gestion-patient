package com.test.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.springframework.context.ApplicationContext;

import com.dirkfw.annotation.Controller;
import com.dirkfw.annotation.JsonResponse;
import com.dirkfw.annotation.ObjectParam;
import com.dirkfw.annotation.RequestParam;
import com.dirkfw.annotation.SessionRequired;
import com.dirkfw.annotation.UrlMapping;
import com.dirkfw.exception.DfwException;
import com.dirkfw.mapping.ModelAndView;
import com.dirkfw.mapping.UrlHTTPMethod;
import com.dirkfw.session.DfwSession;
import com.test.config.Proprietes;
import com.test.model.Medecin;
import com.test.model.Patient;
import com.test.model.Role;
import com.test.service.PatientService;
import com.test.view.Erreurs;
import com.test.view.Pages;
import com.test.view.PatientView;
import com.test.view.Saisie;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class PatientController {
    private PatientService service(ApplicationContext ctx) {
        return ctx.getBean("patientService", PatientService.class);
    }

    private static void redirectToList(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.sendRedirect(request.getContextPath() + "/patients");
    }

    private Patient findOr404(ApplicationContext ctx, Long id) {
        Patient patient = service(ctx).findById(id);
        if (patient == null) {
            throw new DfwException(HttpServletResponse.SC_NOT_FOUND,
                    "Patient introuvable (id=" + id + ")");
        }
        return patient;
    }

    private static boolean refuser(DfwSession session, HttpServletRequest request,
                                   HttpServletResponse response) throws IOException {
        if (Role.MEDECIN.equals(session.getAttribute(AuthController.SESSION_ROLE))) return false;
        response.sendRedirect(request.getContextPath() + "/login");
        return true;
    }

    @UrlMapping("/")
    public ModelAndView home(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        redirectToList(request, response);
        return null;
    }

    @UrlMapping("/patients")
    public ModelAndView list(ApplicationContext ctx, DfwSession session,
                             HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (refuser(session, request, response)) return null;
        ModelAndView mv = Pages.view("patient-list", ctx, session);
        mv.setAttribute("patients", service(ctx).findAll());
        return mv;
    }

    @UrlMapping("/patients/fiche")
    public ModelAndView fiche(@RequestParam(name = "id") Long id,
                              ApplicationContext ctx, DfwSession session,
                              HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (refuser(session, request, response)) return null;
        ModelAndView mv = Pages.view("patient-fiche", ctx, session);
        mv.setAttribute("patient", findOr404(ctx, id));
        String qrcode = Proprietes.get("qrcode.url");
        if (qrcode != null) mv.setAttribute("qrcodeUrl", qrcode.replace("{id}", String.valueOf(id)));
        return mv;
    }

    @UrlMapping("/patients/search")
    public ModelAndView search(
            @RequestParam(name = "texte", isRequired = false) String texte,
            @RequestParam(name = "sexe", isRequired = false) String sexe,
            @RequestParam(name = "cin", isRequired = false) String cin,
            @RequestParam(name = "nationalite", isRequired = false) String nationalite,
            @RequestParam(name = "dateNaissance_min", isRequired = false) String neApres,
            @RequestParam(name = "dateNaissance_max", isRequired = false) String neAvant,
            ApplicationContext ctx, DfwSession session,
            HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (refuser(session, request, response)) return null;
        LocalDate min = parseDate(neApres);
        LocalDate max = parseDate(neAvant);
        if (min != null && max != null && min.isAfter(max)) {
            LocalDate t = min;
            min = max;
            max = t;
        }
        ModelAndView mv = Pages.view("patient-search", ctx, session);
        mv.setAttribute("patients", service(ctx).search(texte, sexe, cin, nationalite, min, max));
        return mv;
    }

    @JsonResponse
    @UrlMapping("/api")
    public List<Patient> getAll(ApplicationContext ctx, HttpServletRequest request) {
        if (!Proprietes.cleApiValide(request.getHeader("X-Api-Key"))) {
            throw new DfwException(HttpServletResponse.SC_UNAUTHORIZED,
                    "En-tête X-Api-Key absent ou invalide.");
        }
        return service(ctx).findAll();
    }

    @UrlMapping("/patients/new")
    public ModelAndView createForm(ApplicationContext ctx, DfwSession session,
                                   HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        if (refuser(session, request, response)) return null;
        ModelAndView mv = Pages.view("patient-form", ctx, session);
        mv.setAttribute("patient", new Patient());
        return mv;
    }

    @UrlMapping("/patients/edit")
    public ModelAndView editForm(
            @RequestParam(name = "id") Long id,
            ApplicationContext ctx, DfwSession session,
            HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (refuser(session, request, response)) return null;
        ModelAndView mv = Pages.view("patient-form", ctx, session);
        mv.setAttribute("patient", findOr404(ctx, id));
        return mv;
    }

    @SessionRequired(value = Role.MEDECIN, type = Medecin.class)
    @UrlMapping(value = "/patients/save", httpMethod = UrlHTTPMethod.POST)
    public ModelAndView save(
            @ObjectParam(name = "patient") Patient patient,
            @RequestParam(name = "motDePasse", isRequired = false) String motDePasse,
            ApplicationContext ctx,
            DfwSession session,
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        PatientService service = service(ctx);
        Saisie.nettoyer(patient, PatientView.SAISIE);
        Erreurs erreurs = service.validate(patient, motDePasse,
                Saisie.valider(patient, PatientView.SAISIE));
        if (!erreurs.isEmpty()) {
            ModelAndView mv = Pages.view("patient-form", ctx, session);
            mv.setAttribute("patient", patient);
            mv.setAttribute("erreurs", erreurs);
            return mv;
        }

        Patient saved = service.save(patient, motDePasse);
        response.sendRedirect(request.getContextPath() + "/patients/fiche?id=" + saved.getId());
        return null;
    }

    @SessionRequired(value = Role.MEDECIN, type = Medecin.class)
    @UrlMapping(value = "/patients/delete", httpMethod = UrlHTTPMethod.POST)
    public ModelAndView delete(
            @RequestParam(name = "id") Long id,
            ApplicationContext ctx,
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        findOr404(ctx, id);
        service(ctx).delete(id);
        redirectToList(request, response);
        return null;
    }

    private static LocalDate parseDate(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return LocalDate.parse(s.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
