package com.practice.devopslearn.repository;

import com.practice.devopslearn.entity.Primarch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PrimarchRepository extends JpaRepository<Primarch, UUID> {

    List<Primarch> findByIsLoyalTrueOrderByNameAsc();

    List<Primarch> findByIsLoyalFalseOrderByNameAsc();
}
