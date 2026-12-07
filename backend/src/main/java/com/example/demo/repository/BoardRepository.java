package com.example.demo.repository;

import com.example.demo.entity.Board;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BoardRepository extends JpaRepository<Board, Long> {
    Optional<Board> findByCode(String code);
    boolean existsByCode(String code);
    List<Board> findByActiveTrueOrderBySortOrderAsc();
    List<Board> findAllByOrderBySortOrderAsc();
}
