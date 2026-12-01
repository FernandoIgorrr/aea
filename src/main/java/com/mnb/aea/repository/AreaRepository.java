package com.mnb.aea.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mnb.aea.domain.model.Area;

public interface AreaRepository extends JpaRepository<Area, Short> {
    
}
