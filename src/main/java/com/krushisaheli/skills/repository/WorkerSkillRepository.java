
package com.krushisaheli.skills.repository;

import com.krushisaheli.skills.entity.WorkerSkill;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkerSkillRepository
        extends JpaRepository<WorkerSkill, Long> {

    List<WorkerSkill> findByWorker_Id(Long workerId);

    List<WorkerSkill> findByWorker_IdAndSkill_ActiveTrue(Long workerId);

    boolean existsByWorker_IdAndSkill_Id(
            Long workerId,
            Long skillId
    );

    void deleteByWorker_IdAndSkill_Id(
            Long workerId,
            Long skillId
    );

    void deleteByWorker_Id(Long workerId);
}
