package com.juitlearn.example.unit06.repository;

import com.juitlearn.example.unit06.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {
}
