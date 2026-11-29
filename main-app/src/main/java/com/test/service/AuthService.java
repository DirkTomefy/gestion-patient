package com.test.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.test.model.Medecin;
import com.test.model.Utilisateur;
import com.test.repository.UtilisateurRepository;

@Service("authService")
@Transactional(readOnly = true)
public class AuthService {
    private final UtilisateurRepository repository;

    @Autowired
    public AuthService(UtilisateurRepository repository) {
        this.repository = repository;
    }

    public Utilisateur authenticate(String login, String motDePasse) {
        if (login == null || motDePasse == null) return null;

        Utilisateur u = repository.findByLogin(login.trim()).orElse(null);
        if (u == null || u.getMotDePasse() == null) return null;

        byte[] expected = u.getMotDePasse().toLowerCase().getBytes(StandardCharsets.US_ASCII);
        byte[] given = sha256(motDePasse).getBytes(StandardCharsets.US_ASCII);
        return MessageDigest.isEqual(expected, given) ? u : null;
    }

    public Medecin authenticateMedecin(String login, String motDePasse) {
        return authenticate(login, motDePasse) instanceof Medecin m ? m : null;
    }

    public static String sha256(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
