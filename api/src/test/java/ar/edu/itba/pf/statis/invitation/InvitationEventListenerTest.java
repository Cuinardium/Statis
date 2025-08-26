package ar.edu.itba.pf.statis.invitation;

import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.institution.membership.UserAddedToInstitutionEvent;
import ar.edu.itba.pf.statis.user.User;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

@ExtendWith(MockitoExtension.class)
public class InvitationEventListenerTest {

    private static final Long TEST_USER_ID = 1L;
    private static final Long TEST_INSTITUTION_ID = 2L;
    private static final Long OTHER_INSTITUTION_ID = 3L;

    @Mock
    private InvitationRepository invitationRepository;

    @InjectMocks
    private InvitationEventListener invitationEventListener;

    @Test
    public void handleUserAddedToInstitution_shouldCancelOtherPendingInvitations() {
        // Create the event
        Object source = new Object();
        UserAddedToInstitutionEvent event = new UserAddedToInstitutionEvent(source, TEST_USER_ID, TEST_INSTITUTION_ID);

        // Create mock invitations
        Invitation invitationToKeep = new Invitation();
        invitationToKeep.setId(1L);
        invitationToKeep.setInvitedUser(new User());
        invitationToKeep.getInvitedUser().setId(TEST_USER_ID);
        invitationToKeep.setInstitution(new Institution());
        invitationToKeep.getInstitution().setId(TEST_INSTITUTION_ID); // Same institution as the event
        invitationToKeep.setStatus(InvitationStatus.PENDING);

        Invitation invitationToCancel = new Invitation();
        invitationToCancel.setId(2L);
        invitationToCancel.setInvitedUser(new User());
        invitationToCancel.getInvitedUser().setId(TEST_USER_ID);
        invitationToCancel.setInstitution(new Institution());
        invitationToCancel.getInstitution().setId(OTHER_INSTITUTION_ID); // Different institution
        invitationToCancel.setStatus(InvitationStatus.PENDING);

        // Mock repository to return both invitations
        Mockito.when(invitationRepository.findAllByInvitedUserIdAndStatus(TEST_USER_ID, InvitationStatus.PENDING))
                .thenReturn(List.of(invitationToKeep, invitationToCancel));

        // Execute the event handler
        invitationEventListener.handleUserAddedToInstitution(event);

        // Verify that only the invitation from a different institution is cancelled
        Mockito.verify(invitationRepository).save(invitationToCancel);
        Mockito.verify(invitationRepository, Mockito.never()).save(invitationToKeep);
        Mockito.verify(invitationRepository).findAllByInvitedUserIdAndStatus(TEST_USER_ID, InvitationStatus.PENDING);
    }

    @Test
    public void handleUserAddedToInstitution_shouldHandleNoPendingInvitations() {
        // Create the event
        Object source = new Object();
        UserAddedToInstitutionEvent event = new UserAddedToInstitutionEvent(source, TEST_USER_ID, TEST_INSTITUTION_ID);

        // Mock repository to return empty list
        Mockito.when(invitationRepository.findAllByInvitedUserIdAndStatus(TEST_USER_ID, InvitationStatus.PENDING))
                .thenReturn(List.of());

        // Execute the event handler
        invitationEventListener.handleUserAddedToInstitution(event);

        // Verify that no save operations were performed
        Mockito.verify(invitationRepository, Mockito.never()).save(Mockito.any());
        Mockito.verify(invitationRepository).findAllByInvitedUserIdAndStatus(TEST_USER_ID, InvitationStatus.PENDING);
    }
}