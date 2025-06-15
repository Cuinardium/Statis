package ar.edu.itba.pf.statis.team.membership;

import ar.edu.itba.pf.statis.team.membership.dto.CreateTeamMemberRequest;
import ar.edu.itba.pf.statis.team.membership.dto.UpdateTeamMemberRequest;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

import java.util.Optional;

/** TeamMemberService */
public interface TeamMemberService {

    Slice<TeamMember> getTeamMembers(
            long requesterId, long institutionId, long teamId, Pageable pageable);

    TeamMember addTeamMember(
            long creatorId, long institutionId, long teamId, CreateTeamMemberRequest request);

    Optional<TeamMember> getTeamMember(
            long requesterId, long institutionId, long teamId, long memberId);

    TeamMember updateTeamMember(
            long currentUserId,
            long institutionId,
            long teamId,
            long memberId,
            UpdateTeamMemberRequest request);

    void deleteTeamMember(long currentUserId, long institutionId, long teamId, long memberId);
}
