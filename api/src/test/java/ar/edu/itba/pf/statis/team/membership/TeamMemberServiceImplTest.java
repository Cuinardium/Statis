package ar.edu.itba.pf.statis.team.membership;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.team.Team;
import ar.edu.itba.pf.statis.team.TeamService;
import ar.edu.itba.pf.statis.team.exception.TeamNotFoundException;
import ar.edu.itba.pf.statis.user.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class TeamMemberServiceImplTest {
    private static final Long TEST_TEAM_ID = 1L;
    private static final Long TEST_REQUESTER_ID = 2L;
    private static final Long TEST_INSTITUTION_ID = 3L;

    @Mock
    private TeamMemberRepository teamMemberRepository;
    @Mock
    private AccessControlService accessControlService;
    @Mock
    private TeamService teamService;
    @Mock
    private UserService userService;
    @InjectMocks
    private TeamMemberServiceImpl tms;

    // ========== GET TEAM MEMBERS ==========

    @Test
    public void getTeamMembers_shouldThrowTeamNotFoundException_whenTeamIsNotPartOfTheInstitution() {
        Pageable pageable = PageRequest.of(0, 10);
        Mockito.when(teamService.getTeamById(TEST_TEAM_ID, TEST_INSTITUTION_ID, TEST_REQUESTER_ID)).thenReturn(Optional.empty());

        Assertions.assertThrows(TeamNotFoundException.class, () -> tms.getTeamMembers(TEST_REQUESTER_ID, TEST_INSTITUTION_ID, TEST_TEAM_ID, pageable));
    }

    @Test
    public void getTeamMembers_shouldReturnTeamMembers () {
        Pageable pageable = PageRequest.of(0, 10);
        Team team = new Team();
        team.setId(TEST_TEAM_ID);
        TeamMember teamMember = new TeamMember();
        TeamMember teamMember2 = new TeamMember();
        Page<TeamMember> expectedPage = new PageImpl<>(List.of(teamMember, teamMember2));

        Mockito.when(teamService.getTeamById(TEST_TEAM_ID, TEST_INSTITUTION_ID, TEST_REQUESTER_ID)).thenReturn(Optional.of(team));
        Mockito.when(teamMemberRepository.findAllByTeamId(TEST_TEAM_ID, pageable)).thenReturn(expectedPage);

        Slice<TeamMember> teamMemberSlice =  tms.getTeamMembers(TEST_REQUESTER_ID, TEST_INSTITUTION_ID, TEST_TEAM_ID, pageable);

        Assertions.assertNotNull(teamMemberSlice);
        Assertions.assertEquals(teamMemberSlice, expectedPage);
    }
}
