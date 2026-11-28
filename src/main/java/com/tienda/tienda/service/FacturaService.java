package com.tienda.tienda.service;

import com.tienda.tienda.domain.Factura;
import com.tienda.tienda.repository.FacturaRepository;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FacturaService {

    private final FacturaRepository facturaRepository;

    public FacturaService(FacturaRepository facturaRepository) {
        this.facturaRepository = facturaRepository;
    }

    @Transactional(readOnly = true)
    public Optional<Factura> getFacturaConVentas(Integer idFactura, String username) {
        return facturaRepository.findByIdFacturaConDetalle(idFactura, username);
    }
}
