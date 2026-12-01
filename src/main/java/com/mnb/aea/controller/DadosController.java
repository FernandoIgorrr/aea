package com.mnb.aea.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mnb.aea.domain.model.Area;
import com.mnb.aea.domain.model.Cidade;
import com.mnb.aea.domain.model.TipoDeContrato;
import com.mnb.aea.service.AreaService;
import com.mnb.aea.service.CidadeService;
import com.mnb.aea.service.TipoDeContratoService;

@RestController
@RequestMapping ("/dados")
public class DadosController {
    
    private final CidadeService cidadeService;
    private final AreaService areaService;
    private final TipoDeContratoService tipoDeContratoService;

    public DadosController(CidadeService cidadeService, AreaService areaService, TipoDeContratoService tipoDeContratoService) {
        this.cidadeService = cidadeService;
        this.areaService = areaService;
        this.tipoDeContratoService = tipoDeContratoService;
    }
    
    @GetMapping("/cidades")
    public List<Cidade> buscarCidades() {
        return cidadeService.findAll();
    }

    @GetMapping("/areas")
    public List<Area> buscarAreas() {
        return areaService.findAll();
    }

    @GetMapping("/tipos-de-contrato")
    public List<TipoDeContrato> buscarTiposDeContrato() {
        return tipoDeContratoService.findAll();
    }
}
