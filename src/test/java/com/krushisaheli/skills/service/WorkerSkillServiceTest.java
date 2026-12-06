
package com.krushisaheli.skills.service;

import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;
import com.krushisaheli.skills.dto.SkillResponse;
import com.krushisaheli.skills.dto.UpdateWorkerSkillsRequest;
import com.krushisaheli.skills.entity.Skill;
import com.krushisaheli.skills.entity.WorkerSkill;
import com.krushisaheli.skills.repository.SkillRepository;
import com.krushisaheli.skills.repository.WorkerSkillRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WorkerSkillServiceTest {

    @Mock
    private WorkerSkillRepository workerSkillRepository;

    @Mock
    private SkillRepository skillRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private WorkerSkillService workerSkillService;

    private User mockWorker(String email) {
        User worker = mock(User.class);

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(worker));

        when(worker.getRoles()).thenReturn(Set.of(Role.WORKER));

        return worker;
    }

    private Skill createSkill(
            Long id,
            String name,
            String description,
            boolean active
    ) {
        Skill skill = new Skill();
        skill.setId(id);
        skill.setName(name);
        skill.setDescription(description);
        skill.setActive(active);
        return skill;
    }

    @Test
    void shouldUpdateWorkerSkillsSuccessfully() {

        User worker = mockWorker("worker@example.com");
        when(worker.getId()).thenReturn(10L);

        Skill harvesting = createSkill(
                1L, "Harvesting", "Crop harvesting", true
        );

        Skill planting = createSkill(
                2L, "Planting", "Seed planting", true
        );

        List<Skill> skills = List.of(harvesting, planting);

        when(skillRepository.findAllById(any()))
                .thenReturn(skills);

        UpdateWorkerSkillsRequest request =
                new UpdateWorkerSkillsRequest(List.of(1L, 2L));

        List<SkillResponse> response =
                workerSkillService.updateMySkills(
                        request,
                        "worker@example.com"
                );

        assertThat(response).hasSize(2);

        assertThat(response.get(0).skillId()).isEqualTo(1L);
        assertThat(response.get(0).name()).isEqualTo("Harvesting");
        assertThat(response.get(0).description())
                .isEqualTo("Crop harvesting");
        assertThat(response.get(0).active()).isTrue();

        assertThat(response.get(1).skillId()).isEqualTo(2L);
        assertThat(response.get(1).name()).isEqualTo("Planting");

        verify(workerSkillRepository).deleteByWorker_Id(10L);
        verify(workerSkillRepository).saveAll(any());
    }

    @Test
    void shouldReplacePreviouslySelectedSkills() {

        User worker = mockWorker("worker@example.com");
        when(worker.getId()).thenReturn(10L);

        Skill newSkill = createSkill(
                3L, "Irrigation", "Watering crops", true
        );

        when(skillRepository.findAllById(any()))
                .thenReturn(List.of(newSkill));

        UpdateWorkerSkillsRequest request =
                new UpdateWorkerSkillsRequest(List.of(3L));

        workerSkillService.updateMySkills(
                request,
                "worker@example.com"
        );

        InOrder inOrder = inOrder(workerSkillRepository);

        inOrder.verify(workerSkillRepository)
                .deleteByWorker_Id(10L);

        inOrder.verify(workerSkillRepository)
                .saveAll(any());
    }

    @Test
    void shouldRejectDuplicateSkillIds() {

        mockWorker("worker@example.com");

        UpdateWorkerSkillsRequest request =
                new UpdateWorkerSkillsRequest(List.of(1L, 1L));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> workerSkillService.updateMySkills(
                        request,
                        "worker@example.com"
                )
        );

        assertThat(exception.getMessage())
                .isEqualTo("Duplicate skill IDs are not allowed");

        verifyNoInteractions(skillRepository);
        verifyNoInteractions(workerSkillRepository);
    }

    @Test
    void shouldRejectNonExistingSkills() {

        mockWorker("worker@example.com");

        when(skillRepository.findAllById(any()))
                .thenReturn(List.of(
                        createSkill(
                                1L, "Harvesting", "Crop harvesting", true
                        )
                ));

        UpdateWorkerSkillsRequest request =
                new UpdateWorkerSkillsRequest(List.of(1L, 2L));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> workerSkillService.updateMySkills(
                        request,
                        "worker@example.com"
                )
        );

        assertThat(exception.getMessage())
                .isEqualTo("One or more skills do not exist");

        verify(workerSkillRepository, never())
                .deleteByWorker_Id(any());

        verify(workerSkillRepository, never())
                .saveAll(any());
    }

    @Test
    void shouldRejectInactiveSkills() {

        mockWorker("worker@example.com");

        Skill inactiveSkill = createSkill(
                1L, "Harvesting", "Crop harvesting", false
        );

        when(skillRepository.findAllById(any()))
                .thenReturn(List.of(inactiveSkill));

        UpdateWorkerSkillsRequest request =
                new UpdateWorkerSkillsRequest(List.of(1L));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> workerSkillService.updateMySkills(
                        request,
                        "worker@example.com"
                )
        );

        assertThat(exception.getMessage())
                .isEqualTo("Inactive skills cannot be selected");

        verify(workerSkillRepository, never())
                .deleteByWorker_Id(any());

        verify(workerSkillRepository, never())
                .saveAll(any());
    }

    @Test
    void shouldRejectFarmerManagingWorkerSkills() {

        User farmer = mock(User.class);

        when(userRepository.findByEmail("farmer@example.com"))
                .thenReturn(Optional.of(farmer));

        when(farmer.getRoles()).thenReturn(Set.of(Role.FARMER));

        UpdateWorkerSkillsRequest request =
                new UpdateWorkerSkillsRequest(List.of(1L));

        assertThrows(
                AccessDeniedException.class,
                () -> workerSkillService.updateMySkills(
                        request,
                        "farmer@example.com"
                )
        );

        verifyNoInteractions(skillRepository);
        verifyNoInteractions(workerSkillRepository);
    }

    @Test
    void shouldRejectUnknownUser() {

        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        UpdateWorkerSkillsRequest request =
                new UpdateWorkerSkillsRequest(List.of(1L));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> workerSkillService.updateMySkills(
                        request,
                        "unknown@example.com"
                )
        );

        assertThat(exception.getMessage())
                .isEqualTo("User not found");

        verifyNoInteractions(skillRepository);
        verifyNoInteractions(workerSkillRepository);
    }

    @Test
    void shouldGetWorkerSelectedSkills() {

        User worker = mockWorker("worker@example.com");
        when(worker.getId()).thenReturn(10L);

        Skill skill = createSkill(
                1L, "Harvesting", "Crop harvesting", true
        );

        WorkerSkill workerSkill = new WorkerSkill();
        workerSkill.setSkill(skill);

        when(workerSkillRepository.findByWorker_Id(10L))
                .thenReturn(List.of(workerSkill));

        List<SkillResponse> response =
                workerSkillService.getMySkills(
                        "worker@example.com"
                );

        assertThat(response).hasSize(1);
        assertThat(response.get(0).skillId()).isEqualTo(1L);
        assertThat(response.get(0).name()).isEqualTo("Harvesting");
        assertThat(response.get(0).active()).isTrue();

        verify(workerSkillRepository)
                .findByWorker_Id(10L);
    }

    @Test
    void shouldReturnEmptyListWhenWorkerHasNoSkills() {

        User worker = mockWorker("worker@example.com");
        when(worker.getId()).thenReturn(10L);

        when(workerSkillRepository.findByWorker_Id(10L))
                .thenReturn(List.of());

        List<SkillResponse> response =
                workerSkillService.getMySkills(
                        "worker@example.com"
                );

        assertThat(response).isEmpty();
    }

    @Test
    void shouldNormalizeEmailBeforeFindingWorker() {

        User worker = mockWorker("worker@example.com");
        when(worker.getId()).thenReturn(10L);

        when(skillRepository.findAllById(any()))
                .thenReturn(List.of(
                        createSkill(
                                1L, "Harvesting", "Crop harvesting", true
                        )
                ));

        UpdateWorkerSkillsRequest request =
                new UpdateWorkerSkillsRequest(List.of(1L));

        workerSkillService.updateMySkills(
                request,
                " Worker@Example.com "
        );

        verify(userRepository)
                .findByEmail("worker@example.com");
    }
}
