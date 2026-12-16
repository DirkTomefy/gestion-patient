package com.test.controller;

import java.util.List;
import java.util.Map;

import org.springframework.context.ApplicationContext;

import com.dirkfw.annotation.Controller;
import com.dirkfw.annotation.JsonResponse;
import com.dirkfw.annotation.RequestParam;
import com.dirkfw.annotation.UrlMapping;
import com.dirkfw.exception.DfwException;
import com.test.config.Proprietes;
import com.test.form.FichePatientApi;
import com.test.form.PatientResumeApi;
import com.test.model.Consultation;
import com.test.model.Patient;
import com.test.service.ConsultationService;
import com.test.service.PatientService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class ApiController {
    private static void verifierCle(HttpServletRequest request) {
        if (!Proprietes.cleApiValide(request.getHeader("X-Api-Key"))) {
            throw new DfwException(HttpServletResponse.SC_UNAUTHORIZED, "En-tête X-Api-Key absent ou invalide.");
        }
    }

    @JsonResponse
    @UrlMapping("/api/patients")
    public List<PatientResumeApi> patients(@RequestParam(name = "q", isRequired = false) String q,
                                           ApplicationContext ctx, HttpServletRequest request) {
        verifierCle(request);
        Map<Long, Long> nombres = ctx.getBean("consultationService", ConsultationService.class).nombreParPatient();
        return ctx.getBean("patientService", PatientService.class).rechercher(q).stream()
                .map(p -> new PatientResumeApi(p, nombres.getOrDefault(p.getId(), 0L)))
                .toList();
    }

    @JsonResponse
    @UrlMapping("/api/patient")
    public FichePatientApi patient(@RequestParam(name = "id") Long id,
                                   ApplicationContext ctx, HttpServletRequest request) {
        verifierCle(request);
        Patient patient = ctx.getBean("patientService", PatientService.class).findById(id);
        if (patient == null) {
            throw new DfwException(HttpServletResponse.SC_NOT_FOUND, "Patient introuvable (id=" + id + ")");
        }
        return new FichePatientApi(patient,
                ctx.getBean("consultationService", ConsultationService.class).findByPatient(id));
    }

    @JsonResponse
    @UrlMapping("/api/consultation")
    public Consultation consultation(@RequestParam(name = "id") Long id,
                                     ApplicationContext ctx, HttpServletRequest request) {
        verifierCle(request);
        Consultation consultation = ctx.getBean("consultationService", ConsultationService.class).findById(id);
        if (consultation == null) {
            throw new DfwException(HttpServletResponse.SC_NOT_FOUND, "Consultation introuvable (id=" + id + ")");
        }
        return consultation;
    }
}
