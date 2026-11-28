package com.tienda.tienda.service;

import com.tienda.tienda.domain.Constante;
import com.tienda.tienda.repository.ConstanteRepository;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConstanteService {

    private final ConstanteRepository constanteRepository;

    public ConstanteService(ConstanteRepository constanteRepository) {
        this.constanteRepository = constanteRepository;
    }

    @Transactional(readOnly = true)
    public List<Constante> getConstantes() {
        return constanteRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Constante getConstante(Integer idConstante) {
        return constanteRepository.findById(idConstante).orElseThrow(NoSuchElementException::new);
    }

    @Transactional(readOnly = true)
    public Optional<Constante> findByAtributo(String atributo) {
        return constanteRepository.findByAtributo(atributo);
    }

    @Transactional
    public void save(Constante formulario) {
        Constante constante = formulario.getIdConstante() == null
                ? new Constante()
                : getConstante(formulario.getIdConstante());
        constante.setAtributo(formulario.getAtributo().strip());
        constante.setValor(formulario.getValor());
        constanteRepository.saveAndFlush(constante);
    }

    @Transactional
    public void delete(Integer idConstante) {
        constanteRepository.delete(getConstante(idConstante));
        constanteRepository.flush();
    }
}
