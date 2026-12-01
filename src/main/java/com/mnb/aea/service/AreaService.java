package com.mnb.aea.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.mnb.aea.domain.model.Area;
import com.mnb.aea.repository.AreaRepository;

@Service
public class AreaService {
    
    private final AreaRepository areaRepository;

    public AreaService(AreaRepository areaRepository) {
        this.areaRepository = areaRepository;
    }

    public List<Area> findAll() {
        return areaRepository.findAll();
    }
}
