package ar.edu.itba.pf.statis.institution.membership;

import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.institution.membership.dto.UpdateInstitutionMemberRequest;
import ar.edu.itba.pf.statis.user.User;

/** InstitutionMemberService */
public interface InstitutionMemberService {

    Slice<InstitutionMember> getMembers(long institutionId, long requesterId, Pageable pageable);
    Optional<InstitutionMember> getMember(long institutionId, long userId, long requesterId);

    InstitutionMember updateMember(long institutionId, long userId, UpdateInstitutionMemberRequest request, long requesterId);

    void deleteMember(long institutionId, long userId, long requesterId);



    boolean isAdmin(long userId, long institutionId);
    boolean isMember(long userId, long institutionId);
    boolean isCreator(long userId, long institutionId);

    boolean isInAnInstitution(long userId);

    boolean sharesInstitution(long userId, long otherUserId);

    void addMember(Institution institution, User user, InstitutionRole role);
}
