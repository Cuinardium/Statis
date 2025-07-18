package ar.edu.itba.pf.statis.access;

import ar.edu.itba.pf.statis.institution.membership.InstitutionMemberRepository;
import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;
import ar.edu.itba.pf.statis.team.membership.TeamMemberRepository;

import org.springframework.stereotype.Service;

import java.util.List;

/** AccessControlServiceImpl */
@Service
public class AccessControlServiceImpl implements AccessControlService {

    private final InstitutionMemberRepository institutionMemberRepository;
    private final TeamMemberRepository teamMemberRepository;

    public AccessControlServiceImpl(
            InstitutionMemberRepository institutionMemberRepository,
            TeamMemberRepository teamMemberRepository) {
        this.institutionMemberRepository = institutionMemberRepository;
        this.teamMemberRepository = teamMemberRepository;
    }

    @Override
    public boolean isAdmin(long userId, long institutionId) {
        return institutionMemberRepository.existsByInstitutionIdAndUserIdAndRoleIn(
                institutionId, userId, List.of(InstitutionRole.CREATOR, InstitutionRole.ADMIN));
    }

    @Override
    public boolean isMember(long userId, long institutionId) {
        return institutionMemberRepository.existsByUserIdAndInstitutionId(userId, institutionId);
    }

    @Override
    public boolean isCreator(long userId, long institutionId) {
        return institutionMemberRepository.existsByInstitutionIdAndUserIdAndRole(
                institutionId, userId, InstitutionRole.CREATOR);
    }

    @Override
    public boolean isInAnInstitution(long userId) {
        return institutionMemberRepository.existsByUserId(userId);
    }

    @Override
    public boolean sharesInstitution(long userId, long otherUserId) {
        return institutionMemberRepository.existsSharedInstitution(userId, otherUserId);
    }

    @Override
    public boolean isInATeam(long userId) {
        return teamMemberRepository.existsByUserId(userId);
    }

    @Override
    public boolean isTeamMember(long userId, long teamId) {
        return teamMemberRepository.existsByTeamIdAndUserId(teamId, userId);
    }
}
