package com.example.etatCivilPlus.referentiel.services.implementation;

import com.example.etatCivilPlus.exceptions.AppException;
import com.example.etatCivilPlus.referentiel.dto.ReferentielDTO;
import com.example.etatCivilPlus.referentiel.dto.ReferentielRequest;
import com.example.etatCivilPlus.referentiel.enums.ReferentielErrorCode;
import com.example.etatCivilPlus.referentiel.model.Referentiel;
import com.example.etatCivilPlus.referentiel.repository.ReferentielRepository;
import com.example.etatCivilPlus.referentiel.services.interfaces.ReferentielService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReferentielServiceImpl implements ReferentielService {
    private final ReferentielRepository repository;

    public ReferentielServiceImpl(ReferentielRepository repository) {
        this.repository = repository;
    }

    @Override public List<ReferentielDTO> findAll() {
        return repository.findAll().stream().map(this::toDTO).toList();
    }

    @Override public ReferentielDTO findById(Long id) {
        return toDTO(repository.findById(id)
                .orElseThrow(() -> new AppException(ReferentielErrorCode.NOT_FOUND, id)));
    }

    @Override public List<ReferentielDTO> findByCategorie(String categorie) {
        return repository.findByCategorie(categorie).stream().map(this::toDTO).toList();
    }

    @Override public List<ReferentielDTO> findByActif(boolean actif) {
        return repository.findByActif(actif).stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional
    public ReferentielDTO create(ReferentielRequest request) {
        if (repository.existsByCode(request.code())) {
            throw new AppException(ReferentielErrorCode.CODE_ALREADY_EXISTS);
        }
        Referentiel referentiel = new Referentiel(request.code(), request.libelle(), request.categorie(),
                request.description(), request.actif() == null || request.actif());
        return toDTO(repository.save(referentiel));
    }

    @Override
    @Transactional
    public ReferentielDTO update(Long id, ReferentielRequest request) {
        Referentiel referentiel = repository.findById(id)
                .orElseThrow(() -> new AppException(ReferentielErrorCode.NOT_FOUND, id));
        referentiel.setCode(request.code());
        referentiel.setLibelle(request.libelle());
        referentiel.setCategorie(request.categorie());
        referentiel.setDescription(request.description());
        referentiel.setActif(request.actif());
        return toDTO(repository.save(referentiel));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) throw new AppException(ReferentielErrorCode.NOT_FOUND, id);
        repository.deleteById(id);
    }

    private ReferentielDTO toDTO(Referentiel referentiel) {
        return new ReferentielDTO(referentiel.getId(), referentiel.getCode(), referentiel.getLibelle(),
                referentiel.getCategorie(), referentiel.getDescription(), referentiel.getActif(),
                referentiel.getCreatedAt(), referentiel.getUpdatedAt());
    }
}
