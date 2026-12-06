
package com.krushisaheli.skills.service;

import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;
import com.krushisaheli.skills.dto.SkillRequest;
import com.krushisaheli.skills.entity.Skill;
import com.krushisaheli.skills.repository.SkillRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SkillServiceTest {

    @Mock
    private SkillRepository skillRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private SkillService skillService;

    private User mockUserWithRole(Role role) {
        User user = mock(User.class);
        when(user.getRoles()).thenReturn(Set.of(role));
        return user;
    }

    private void authenticateAdmin() {
        User admin = mockUserWithRole(Role.ADMIN);

        when(userRepository.findByEmail("admin@example.com"))
                .thenReturn(Optional.of(admin));
    }

    private void authenticateFarmer() {
        User farmer = mockUserWithRole(Role.FARMER);

        when(userRepository.findByEmail("farmer@example.com"))
                .thenReturn(Optional.of(farmer));
    }

    private Skill createSkill(Long id, String name, boolean active) {
        Skill skill = new Skill();
        skill.setId(id);
        skill.setName(name);
        skill.setDescription("Test description");
        skill.setActive(active);
        return skill;
    }

    @Test
    void createSkillSuccessfully() {
        authenticateAdmin();

        SkillRequest request =
                new SkillRequest("Wheat Harvesting", "Harvesting wheat");

        when(skillRepository.existsByNameIgnoreCase("Wheat Harvesting"))
                .thenReturn(false);

        when(skillRepository.save(any(Skill.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = skillService.createSkill(
                request, "admin@example.com"
        );

        assertEquals("Wheat Harvesting", response.name());
        assertEquals("Harvesting wheat", response.description());
        assertTrue(response.active());

        verify(skillRepository).save(any(Skill.class));
    }

    @Test
    void createSkillTrimsNameAndDescription() {
        authenticateAdmin();

        SkillRequest request =
                new SkillRequest(
                        "  Vegetable Harvesting  ",
                        "  Picking vegetables  "
                );

        when(skillRepository.existsByNameIgnoreCase("Vegetable Harvesting"))
                .thenReturn(false);

        when(skillRepository.save(any(Skill.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = skillService.createSkill(
                request, "admin@example.com"
        );

        assertEquals("Vegetable Harvesting", response.name());
        assertEquals("Picking vegetables", response.description());
    }

    @Test
    void createSkillRejectsDuplicateName() {
        authenticateAdmin();

        SkillRequest request =
                new SkillRequest("Wheat Harvesting", "Description");

        when(skillRepository.existsByNameIgnoreCase("Wheat Harvesting"))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> skillService.createSkill(
                        request, "admin@example.com"
                )
        );

        verify(skillRepository, never()).save(any(Skill.class));
    }

    @Test
    void nonAdminCannotCreateSkill() {
        authenticateFarmer();

        SkillRequest request =
                new SkillRequest("Wheat Harvesting", "Description");

        assertThrows(
                AccessDeniedException.class,
                () -> skillService.createSkill(
                        request, "farmer@example.com"
                )
        );

        verify(skillRepository, never())
                .existsByNameIgnoreCase(anyString());
    }

    @Test
    void unknownUserCannotCreateSkill() {
        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        SkillRequest request =
                new SkillRequest("Wheat Harvesting", "Description");

        assertThrows(
                IllegalArgumentException.class,
                () -> skillService.createSkill(
                        request, "unknown@example.com"
                )
        );

        verify(skillRepository, never()).save(any(Skill.class));
    }

    @Test
    void getAllActiveSkillsSuccessfully() {
        Skill first = createSkill(1L, "Harvesting", true);
        Skill second = createSkill(2L, "Planting", true);

        when(skillRepository.findByActiveTrueOrderByNameAsc())
                .thenReturn(List.of(first, second));

        var responses = skillService.getAllActiveSkills();

        assertEquals(2, responses.size());
        assertEquals("Harvesting", responses.get(0).name());
        assertEquals("Planting", responses.get(1).name());

        verify(skillRepository).findByActiveTrueOrderByNameAsc();
    }

    @Test
    void searchSkillsByNameSuccessfully() {
        Skill skill = createSkill(1L, "Wheat Harvesting", true);

        when(skillRepository
                .findByNameContainingIgnoreCaseAndActiveTrue("Wheat"))
                .thenReturn(List.of(skill));

        var responses = skillService.searchSkills("Wheat");

        assertEquals(1, responses.size());
        assertEquals("Wheat Harvesting", responses.get(0).name());

        verify(skillRepository)
                .findByNameContainingIgnoreCaseAndActiveTrue("Wheat");
    }

    @Test
    void blankSearchReturnsAllActiveSkills() {
        Skill skill = createSkill(1L, "Harvesting", true);

        when(skillRepository.findByActiveTrueOrderByNameAsc())
                .thenReturn(List.of(skill));

        var responses = skillService.searchSkills("   ");

        assertEquals(1, responses.size());
        assertEquals("Harvesting", responses.get(0).name());

        verify(skillRepository).findByActiveTrueOrderByNameAsc();
        verify(skillRepository, never())
                .findByNameContainingIgnoreCaseAndActiveTrue(anyString());
    }

    @Test
    void nullSearchReturnsAllActiveSkills() {
        Skill skill = createSkill(1L, "Planting", true);

        when(skillRepository.findByActiveTrueOrderByNameAsc())
                .thenReturn(List.of(skill));

        var responses = skillService.searchSkills(null);

        assertEquals(1, responses.size());
        assertEquals("Planting", responses.get(0).name());
    }

    @Test
    void deactivateSkillSuccessfully() {
        authenticateAdmin();

        Skill skill = createSkill(1L, "Harvesting", true);

        when(skillRepository.findById(1L))
                .thenReturn(Optional.of(skill));

        when(skillRepository.save(skill)).thenReturn(skill);

        var response = skillService.updateSkillStatus(
                1L, false, "admin@example.com"
        );

        assertFalse(response.active());
        verify(skillRepository).save(skill);
    }

    @Test
    void activateSkillSuccessfully() {
        authenticateAdmin();

        Skill skill = createSkill(1L, "Harvesting", false);

        when(skillRepository.findById(1L))
                .thenReturn(Optional.of(skill));

        when(skillRepository.save(skill)).thenReturn(skill);

        var response = skillService.updateSkillStatus(
                1L, true, "admin@example.com"
        );

        assertTrue(response.active());
        verify(skillRepository).save(skill);
    }

    @Test
    void updateStatusRejectsNonexistentSkill() {
        authenticateAdmin();

        when(skillRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> skillService.updateSkillStatus(
                        99L, false, "admin@example.com"
                )
        );

        verify(skillRepository, never()).save(any(Skill.class));
    }

    @Test
    void nonAdminCannotUpdateSkillStatus() {
        authenticateFarmer();

        assertThrows(
                AccessDeniedException.class,
                () -> skillService.updateSkillStatus(
                        1L, false, "farmer@example.com"
                )
        );

        verify(skillRepository, never()).findById(any());
        verify(skillRepository, never()).save(any(Skill.class));
    }
}
