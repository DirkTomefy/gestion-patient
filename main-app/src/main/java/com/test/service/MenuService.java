package com.test.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.test.model.MenuDynamique;
import com.test.repository.MenuDynamiqueRepository;

@Service("menuService")
@Transactional(readOnly = true)
public class MenuService {

    public record Noeud(Long id, String libelle, String href, String icone, int niveau, List<Noeud> enfants) {
        public boolean isFeuille() { return enfants.isEmpty(); }
    }

    private final MenuDynamiqueRepository repository;

    @Autowired
    public MenuService(MenuDynamiqueRepository repository) {
        this.repository = repository;
    }

    public List<Noeud> arbre(String role, Long idUtilisateur) {
        List<MenuDynamique> visibles = repository.findVisibles(role, idUtilisateur);
        Map<Long, Noeud> parId = new LinkedHashMap<>();
        for (MenuDynamique m : visibles) {
            parId.put(m.getId(), new Noeud(m.getId(), m.getLibelle(), m.getHref(),
                    m.getIcone(), m.getNiveau(), new ArrayList<>()));
        }
        List<Noeud> racines = new ArrayList<>();
        for (MenuDynamique m : visibles) {
            Noeud n = parId.get(m.getId());
            if (m.getIdParent() == null) {
                racines.add(n);
            } else if (parId.containsKey(m.getIdParent())) {
                parId.get(m.getIdParent()).enfants().add(n);
            }
        }
        return elaguer(racines);
    }

    private static List<Noeud> elaguer(List<Noeud> noeuds) {
        List<Noeud> garde = new ArrayList<>();
        for (Noeud n : noeuds) {
            List<Noeud> enfants = elaguer(n.enfants());
            if (n.href() != null || !enfants.isEmpty()) {
                garde.add(new Noeud(n.id(), n.libelle(), n.href(), n.icone(), n.niveau(), enfants));
            }
        }
        return garde;
    }
}
