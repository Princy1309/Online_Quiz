package com.example.onlinequiz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.onlinequiz.entity.Option;

public interface OptionRepository extends JpaRepository<Option, Long> {
}
