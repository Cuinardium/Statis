package ar.edu.itba.pf.statis.match.event;

import static org.assertj.core.api.Assertions.assertThat;

import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;
import ar.edu.itba.pf.statis.match.event.dto.CreateEventParticipantRequest;
import ar.edu.itba.pf.statis.match.event.dto.CreateEventRequest;
import ar.edu.itba.pf.statis.match.event.dto.EventDto;
import ar.edu.itba.pf.statis.match.event.enums.*;
import ar.edu.itba.pf.statis.team.membership.TeamRole;
import ar.edu.itba.pf.statis.testsupport.IntegrationTestBase;
import ar.edu.itba.pf.statis.testsupport.util.SliceResponse;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class EventIntegrationTest extends IntegrationTestBase {

  @Autowired private EventTestClient eventTestClient;
  @Autowired private EventRepository eventRepository;

  @Nested
  class GetEvents {

    @Test
    void shouldReturnEventsWhenInstitutionMemberRequestsEvents() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-member")
              .createInstitution("Test Institution")
              .addMember("sub-member", InstitutionRole.MEMBER)
              .createTeam("Test Team")
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createEvent("Test Team", "Opponent Team", EventKind.TIMEOUT, 1800, Side.OURS)
              .build();

      var token = tokenHelper.issueAccessToken("sub-member");

      ResponseEntity<SliceResponse<EventDto>> response =
          eventTestClient.getEvents(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              "");

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
      assertThat(response.getBody()).isNotNull();
      assertThat(response.getBody().content()).isNotNull();
      assertThat(response.getBody().content()).hasSize(1);
      assertThat(scenario.events().getFirst().getKind()).isEqualTo(EventKind.TIMEOUT);
    }

    @Test
    void shouldReturnEventsWhenInstitutionAdminRequestsEvents() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .createTeam("Test Team")
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createEvent("Test Team", "Opponent Team", EventKind.FOUL, 2700, Side.OPPONENT)
              .build();

      var token = tokenHelper.issueAccessToken("sub-admin");

      ResponseEntity<SliceResponse<EventDto>> response =
          eventTestClient.getEvents(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              "");

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
      assertThat(response.getBody()).isNotNull();
      assertThat(response.getBody().content()).isNotNull();
      assertThat(response.getBody().content()).hasSize(1);
      assertThat(scenario.events().getFirst().getKind()).isEqualTo(EventKind.FOUL);
    }

    @Test
    void shouldFilterEventsByKindWhenKindProvided() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .createTeam("Test Team")
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createEvent("Test Team", "Opponent Team", EventKind.SHOT, 1800, Side.OURS)
              .createEvent("Test Team", "Opponent Team", EventKind.FOUL, 2700, Side.OPPONENT)
              .build();

      var adminToken = tokenHelper.issueAccessToken("sub-admin");

      ResponseEntity<SliceResponse<EventDto>> response =
          eventTestClient.getEvents(
              adminToken,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              "?kind=SHOT");

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
      assertThat(response.getBody()).isNotNull();
      List<EventDto> events = response.getBody().content();
      assertThat(events).isNotEmpty();
      assertThat(events).allMatch(event -> event.getKind() == EventKind.SHOT);
    }

    @Test
    void shouldReturnEmptyListWhenNoEventsMatchFilter() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .createTeam("Test Team")
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createEvent("Test Team", "Opponent Team", EventKind.SHOT, 1800, Side.OURS)
              .build();

      var adminToken = tokenHelper.issueAccessToken("sub-admin");

      ResponseEntity<SliceResponse<EventDto>> response =
          eventTestClient.getEvents(
              adminToken,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              "?kind=FOUL");

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
      assertThat(response.getBody()).isNotNull();
      assertThat(response.getBody().content()).isEmpty();
    }

    @Test
    void shouldReturnNotFoundWhenUserNotInInstitution() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .createTeam("Test Team")
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createUser("sub-outsider")
              .build();

      var token = tokenHelper.issueAccessToken("sub-outsider");

      ResponseEntity<SliceResponse<EventDto>> response =
          eventTestClient.getEvents(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              "");

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnNotFoundWhenInstitutionDoesNotExist() {
      factory.newScenario().createUser("sub-user").build();

      var token = tokenHelper.issueAccessToken("sub-user");

      ResponseEntity<SliceResponse<EventDto>> response =
          eventTestClient.getEvents(token, 999L, 1L, 1L, "");

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnNotFoundWhenTeamDoesNotExist() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-member")
              .createInstitution("Test Institution")
              .addMember("sub-member", InstitutionRole.MEMBER)
              .build();

      var token = tokenHelper.issueAccessToken("sub-member");

      ResponseEntity<SliceResponse<EventDto>> response =
          eventTestClient.getEvents(token, scenario.institution().getId(), 999L, 1L, "");

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnNotFoundWhenMatchDoesNotExist() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-member")
              .createInstitution("Test Institution")
              .addMember("sub-member", InstitutionRole.MEMBER)
              .createTeam("Test Team")
              .build();

      var token = tokenHelper.issueAccessToken("sub-member");

      ResponseEntity<SliceResponse<EventDto>> response =
          eventTestClient.getEvents(
              token, scenario.institution().getId(), scenario.teams().getFirst().getId(), 999L, "");

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
  }

  @Nested
  class CreateEvent {

    @Test
    void shouldReturnOptimisticIdWhenEventCreatedUsingClientId() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .createTeam("Test Team")
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .build();

      var token = tokenHelper.issueAccessToken("sub-admin");
      var request =
          CreateEventRequest.builder()
              .kind(EventKind.TIMEOUT)
              .clockSeconds(2700)
              .side(Side.OURS)
              .build();
      request.setClientId(150L);

      ResponseEntity<EventDto> response =
          eventTestClient.postEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              request);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
      assertThat(response.getBody()).isNotNull();
      assertThat(response.getBody().getKind()).isEqualTo(EventKind.TIMEOUT);
      assertThat(response.getBody().getClockSeconds()).isEqualTo(2700);
      assertThat(response.getBody().getClientId()).isNotNull();
      assertThat(response.getBody().getClientId()).isEqualTo(150L);

      assertThat(eventRepository.findAll()).hasSize(1);
      var event =
          eventRepository
              .findByIdAndMatchId(response.getBody().getId(), scenario.matches().getFirst().getId())
              .orElseThrow();
      assertThat(event.getKind()).isEqualTo(EventKind.TIMEOUT);
      assertThat(event.getClockSeconds()).isEqualTo(2700);
      assertThat(event.getSide()).isEqualTo(Side.OURS);

    }

    @Test
    void shouldCreateTimeoutEventWhenInstitutionAdminCreatesValidEvent() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .createTeam("Test Team")
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .build();

      var token = tokenHelper.issueAccessToken("sub-admin");
      var request =
          CreateEventRequest.builder()
              .kind(EventKind.TIMEOUT)
              .clockSeconds(2700)
              .side(Side.OURS)
              .build();

      ResponseEntity<EventDto> response =
          eventTestClient.postEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              request);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
      assertThat(response.getBody()).isNotNull();
      assertThat(response.getBody().getKind()).isEqualTo(EventKind.TIMEOUT);
      assertThat(response.getBody().getClockSeconds()).isEqualTo(2700);

      assertThat(eventRepository.findAll()).hasSize(1);
      var event =
          eventRepository
              .findByIdAndMatchId(response.getBody().getId(), scenario.matches().getFirst().getId())
              .orElseThrow();
      assertThat(event.getKind()).isEqualTo(EventKind.TIMEOUT);
      assertThat(event.getClockSeconds()).isEqualTo(2700);
      assertThat(event.getSide()).isEqualTo(Side.OURS);
    }


    @Test
    void shouldCreateSanctionEventWhenAllRequiredFieldsProvided() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createUser("sub-player")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .addMember("sub-player", InstitutionRole.MEMBER)
              .createTeam("Test Team")
              .addTeamMember("Test Team", "sub-player", 10, TeamRole.PLAYER)
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createAssignment("Test Team", "Opponent Team", "sub-player")
              .build();

      var token = tokenHelper.issueAccessToken("sub-admin");

      var participants =
          Set.of(
              new CreateEventParticipantRequest(
                  ParticipantRole.PRIMARY,
                  Side.OURS,
                  scenario.getUser("sub-player").getId(),
                  null));

      var request =
          CreateEventRequest.builder()
              .kind(EventKind.SANCTION)
              .clockSeconds(2700)
              .sanction(Sanction.YELLOW)
              .participants(participants)
              .build();

      ResponseEntity<EventDto> response =
          eventTestClient.postEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              request);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
      assertThat(response.getBody()).isNotNull();
      assertThat(response.getBody().getKind()).isEqualTo(EventKind.SANCTION);
      assertThat(response.getBody().getClockSeconds()).isEqualTo(2700);

      assertThat(eventRepository.findAll()).hasSize(1);
      var event =
          eventRepository
              .findByIdAndMatchId(response.getBody().getId(), scenario.matches().getFirst().getId())
              .orElseThrow();
      assertThat(event.getKind()).isEqualTo(EventKind.SANCTION);
      assertThat(event.getClockSeconds()).isEqualTo(2700);
      assertThat(event.getSanction()).isEqualTo(Sanction.YELLOW);

      assertThat(event.getParticipants()).hasSize(1);
      var participant = event.getParticipants().stream().findFirst().get();
      assertThat(participant.getSide()).isEqualTo(Side.OURS);
      assertThat(participant.getRole()).isEqualTo(ParticipantRole.PRIMARY);
      assertThat(participant.getUser().getSub()).isEqualTo("sub-player");
    }

    @Test
    void shouldCreateTeamFoulEventWhenAllRequiredFieldsProvided() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createUser("sub-player")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .addMember("sub-player", InstitutionRole.MEMBER)
              .createTeam("Test Team")
              .addTeamMember("Test Team", "sub-player", 10, TeamRole.PLAYER)
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createAssignment("Test Team", "Opponent Team", "sub-player")
              .build();

      var token = tokenHelper.issueAccessToken("sub-admin");

      var request =
          CreateEventRequest.builder()
              .kind(EventKind.FOUL)
              .clockSeconds(2700)
              .foulType(FoulType.PASSIVE)
              .side(Side.OURS)
              .build();

      ResponseEntity<EventDto> response =
          eventTestClient.postEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              request);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
      assertThat(response.getBody()).isNotNull();
      assertThat(response.getBody().getKind()).isEqualTo(EventKind.FOUL);
      assertThat(response.getBody().getClockSeconds()).isEqualTo(2700);

      assertThat(eventRepository.findAll()).hasSize(1);
      var event =
          eventRepository
              .findByIdAndMatchId(response.getBody().getId(), scenario.matches().getFirst().getId())
              .orElseThrow();
      assertThat(event.getKind()).isEqualTo(EventKind.FOUL);
      assertThat(event.getClockSeconds()).isEqualTo(2700);
      assertThat(event.getFoulType()).isEqualTo(FoulType.PASSIVE);
      assertThat(event.getSide()).isEqualTo(Side.OURS);

      assertThat(event.getParticipants()).isEmpty();
    }

    @Test
    void shouldCreateSimpleFoulEventWhenAllRequiredFieldsProvided() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createUser("sub-player")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .addMember("sub-player", InstitutionRole.MEMBER)
              .createTeam("Test Team")
              .addTeamMember("Test Team", "sub-player", 10, TeamRole.PLAYER)
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createAssignment("Test Team", "Opponent Team", "sub-player")
              .build();

      var token = tokenHelper.issueAccessToken("sub-admin");

      var participants =
          Set.of(
              new CreateEventParticipantRequest(
                  ParticipantRole.PRIMARY,
                  Side.OURS,
                  scenario.getUser("sub-player").getId(),
                  null));

      var request =
          CreateEventRequest.builder()
              .kind(EventKind.FOUL)
              .clockSeconds(2700)
              .foulType(FoulType.STEP_IN)
              .participants(participants)
              .build();

      ResponseEntity<EventDto> response =
          eventTestClient.postEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              request);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
      assertThat(response.getBody()).isNotNull();
      assertThat(response.getBody().getKind()).isEqualTo(EventKind.FOUL);
      assertThat(response.getBody().getClockSeconds()).isEqualTo(2700);

      assertThat(eventRepository.findAll()).hasSize(1);
      var event =
          eventRepository
              .findByIdAndMatchId(response.getBody().getId(), scenario.matches().getFirst().getId())
              .orElseThrow();
      assertThat(event.getKind()).isEqualTo(EventKind.FOUL);
      assertThat(event.getClockSeconds()).isEqualTo(2700);
      assertThat(event.getFoulType()).isEqualTo(FoulType.STEP_IN);

      assertThat(event.getParticipants()).hasSize(1);
      var participant = event.getParticipants().stream().findFirst().get();
      assertThat(participant.getSide()).isEqualTo(Side.OURS);
      assertThat(participant.getRole()).isEqualTo(ParticipantRole.PRIMARY);
      assertThat(participant.getUser().getSub()).isEqualTo("sub-player");
    }

    @Test
    void shouldCreateComplexFoulEventWhenAllRequiredFieldsProvided() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createUser("sub-player")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .addMember("sub-player", InstitutionRole.MEMBER)
              .createTeam("Test Team")
              .addTeamMember("Test Team", "sub-player", 10, TeamRole.PLAYER)
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createAssignment("Test Team", "Opponent Team", "sub-player")
              .build();

      var token = tokenHelper.issueAccessToken("sub-admin");

      var participants =
          Set.of(
              new CreateEventParticipantRequest(
                  ParticipantRole.PRIMARY,
                  Side.OURS,
                  scenario.getUser("sub-player").getId(),
                  null),
              new CreateEventParticipantRequest(
                  ParticipantRole.SECONDARY,
                  Side.OPPONENT,
                  null,
                  10)
            );

      var request =
          CreateEventRequest.builder()
              .kind(EventKind.FOUL)
              .clockSeconds(2700)
              .foulType(FoulType.FOUL)
              .participants(participants)
              .build();

      ResponseEntity<EventDto> response =
          eventTestClient.postEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              request);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
      assertThat(response.getBody()).isNotNull();
      assertThat(response.getBody().getKind()).isEqualTo(EventKind.FOUL);
      assertThat(response.getBody().getClockSeconds()).isEqualTo(2700);

      assertThat(eventRepository.findAll()).hasSize(1);
      var event =
          eventRepository
              .findByIdAndMatchId(response.getBody().getId(), scenario.matches().getFirst().getId())
              .orElseThrow();
      assertThat(event.getKind()).isEqualTo(EventKind.FOUL);
      assertThat(event.getClockSeconds()).isEqualTo(2700);
      assertThat(event.getFoulType()).isEqualTo(FoulType.FOUL);

      assertThat(event.getParticipants()).hasSize(2);
      var participant = event.getParticipants().stream().filter(p -> p.getSide() == Side.OURS).findFirst().get();
      assertThat(participant.getRole()).isEqualTo(ParticipantRole.PRIMARY);
      assertThat(participant.getUser().getSub()).isEqualTo("sub-player");
      
      participant = event.getParticipants().stream().filter(p -> p.getSide() == Side.OPPONENT).findFirst().get();
      assertThat(participant.getRole()).isEqualTo(ParticipantRole.SECONDARY);
      assertThat(participant.getOpponentShirtNumber()).isEqualTo(10);
    }

    @Test
    void shouldCreateSubstitutionEventWhenAllRequiredFieldsProvided() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createUser("sub-player1")
              .createUser("sub-player2")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .addMember("sub-player1", InstitutionRole.MEMBER)
              .addMember("sub-player2", InstitutionRole.MEMBER)
              .createTeam("Test Team")
              .addTeamMember("Test Team", "sub-player1", 10, TeamRole.PLAYER)
              .addTeamMember("Test Team", "sub-player2", 11, TeamRole.PLAYER)
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createAssignment("Test Team", "Opponent Team", "sub-player1")
              .createAssignment("Test Team", "Opponent Team", "sub-player2")
              .build();

      var token = tokenHelper.issueAccessToken("sub-admin");

      var participants =
          Set.of(
              new CreateEventParticipantRequest(
                  ParticipantRole.PRIMARY,
                  Side.OURS,
                  scenario.getUser("sub-player1").getId(),
                  null),
              new CreateEventParticipantRequest(
                  ParticipantRole.SECONDARY,
                  Side.OURS,
                  scenario.getUser("sub-player2").getId(),
                  null));

      var request =
          CreateEventRequest.builder()
              .kind(EventKind.SUBSTITUTION)
              .clockSeconds(2700)
              .participants(participants)
              .build();

      ResponseEntity<EventDto> response =
          eventTestClient.postEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              request);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
      assertThat(response.getBody()).isNotNull();
      assertThat(response.getBody().getKind()).isEqualTo(EventKind.SUBSTITUTION);
      assertThat(response.getBody().getClockSeconds()).isEqualTo(2700);

      assertThat(eventRepository.findAll()).hasSize(1);
      var event =
          eventRepository
              .findByIdAndMatchId(response.getBody().getId(), scenario.matches().getFirst().getId())
              .orElseThrow();
      assertThat(event.getKind()).isEqualTo(EventKind.SUBSTITUTION);
      assertThat(event.getClockSeconds()).isEqualTo(2700);

      assertThat(event.getParticipants()).hasSize(2);
      var primaryParticipant =
          event.getParticipants().stream()
              .filter(p -> p.getRole() == ParticipantRole.PRIMARY)
              .findFirst()
              .orElseThrow();
      assertThat(primaryParticipant.getSide()).isEqualTo(Side.OURS);
      assertThat(primaryParticipant.getUser().getSub()).isEqualTo("sub-player1");

      var secondaryParticipant =
          event.getParticipants().stream()
              .filter(p -> p.getRole() == ParticipantRole.SECONDARY)
              .findFirst()
              .orElseThrow();
      assertThat(secondaryParticipant.getSide()).isEqualTo(Side.OURS);
      assertThat(secondaryParticipant.getUser().getSub()).isEqualTo("sub-player2");
    }

    @Test
    void shouldCreateShotEventWhenAllRequiredFieldsProvided() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createUser("sub-player")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .addMember("sub-player", InstitutionRole.MEMBER)
              .createTeam("Test Team")
              .addTeamMember("Test Team", "sub-player", 10, TeamRole.PLAYER)
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createAssignment("Test Team", "Opponent Team", "sub-player")
              .build();

      var token = tokenHelper.issueAccessToken("sub-admin");

      var participants =
          Set.of(
              new CreateEventParticipantRequest(
                  ParticipantRole.PRIMARY, Side.OURS, scenario.getUser("sub-player").getId(), null),
              new CreateEventParticipantRequest(ParticipantRole.SECONDARY, Side.OPPONENT, null, 7));

      var request =
          CreateEventRequest.builder()
              .kind(EventKind.SHOT)
              .clockSeconds(2700)
              .shotResult(ShotResult.CENTER)
              .shotZone(Zone.INTERIOR_CENTER)
              .shotConverted(true)
              .participants(participants)
              .build();

      ResponseEntity<EventDto> response =
          eventTestClient.postEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              request);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
      assertThat(response.getBody()).isNotNull();
      assertThat(response.getBody().getKind()).isEqualTo(EventKind.SHOT);
      assertThat(response.getBody().getClockSeconds()).isEqualTo(2700);

      assertThat(eventRepository.findAll()).hasSize(1);
      var event =
          eventRepository
              .findByIdAndMatchId(response.getBody().getId(), scenario.matches().getFirst().getId())
              .orElseThrow();
      assertThat(event.getKind()).isEqualTo(EventKind.SHOT);
      assertThat(event.getClockSeconds()).isEqualTo(2700);
      assertThat(event.getShotResult()).isEqualTo(ShotResult.CENTER);
      assertThat(event.getShotZone()).isEqualTo(Zone.INTERIOR_CENTER);
      assertThat(event.getShotConverted()).isTrue();

      assertThat(event.getParticipants()).hasSize(2);
      var primaryParticipant =
          event.getParticipants().stream()
              .filter(p -> p.getRole() == ParticipantRole.PRIMARY)
              .findFirst()
              .orElseThrow();
      assertThat(primaryParticipant.getSide()).isEqualTo(Side.OURS);
      assertThat(primaryParticipant.getUser().getSub()).isEqualTo("sub-player");

      var secondaryParticipant =
          event.getParticipants().stream()
              .filter(p -> p.getRole() == ParticipantRole.SECONDARY)
              .findFirst()
              .orElseThrow();
      assertThat(secondaryParticipant.getSide()).isEqualTo(Side.OPPONENT);
      assertThat(secondaryParticipant.getUser()).isNull();
      assertThat(secondaryParticipant.getOpponentShirtNumber()).isEqualTo(7);
    }

    @Test
    void shouldCreateSimpleTurnoverEventWhenAllRequiredFieldsProvided() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createUser("sub-player")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .addMember("sub-player", InstitutionRole.MEMBER)
              .createTeam("Test Team")
              .addTeamMember("Test Team", "sub-player", 10, TeamRole.PLAYER)
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createAssignment("Test Team", "Opponent Team", "sub-player")
              .build();

      var token = tokenHelper.issueAccessToken("sub-admin");

      var participants =
          Set.of(
              new CreateEventParticipantRequest(
                  ParticipantRole.PRIMARY,
                  Side.OURS,
                  scenario.getUser("sub-player").getId(),
                  null));

      var request =
          CreateEventRequest.builder()
              .kind(EventKind.TURNOVER)
              .clockSeconds(2700)
              .turnoverReason(TurnoverReason.BAD_PASS)
              .participants(participants)
              .build();

      ResponseEntity<EventDto> response =
          eventTestClient.postEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              request);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
      assertThat(response.getBody()).isNotNull();
      assertThat(response.getBody().getKind()).isEqualTo(EventKind.TURNOVER);

      assertThat(eventRepository.findAll()).hasSize(1);
      var event =
          eventRepository
              .findByIdAndMatchId(response.getBody().getId(), scenario.matches().getFirst().getId())
              .orElseThrow();
      assertThat(event.getKind()).isEqualTo(EventKind.TURNOVER);
      assertThat(event.getClockSeconds()).isEqualTo(2700);
      assertThat(event.getTurnoverReason()).isEqualTo(TurnoverReason.BAD_PASS);

      assertThat(event.getParticipants()).hasSize(1);
      var primaryParticipant =
          event.getParticipants().stream()
              .filter(p -> p.getRole() == ParticipantRole.PRIMARY)
              .findFirst()
              .orElseThrow();
      assertThat(primaryParticipant.getSide()).isEqualTo(Side.OURS);
      assertThat(primaryParticipant.getUser().getSub()).isEqualTo("sub-player");
    }

    @Test
    void shouldCreateComplexTurnoverEventWhenAllRequiredFieldsProvided() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createUser("sub-player")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .addMember("sub-player", InstitutionRole.MEMBER)
              .createTeam("Test Team")
              .addTeamMember("Test Team", "sub-player", 10, TeamRole.PLAYER)
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createAssignment("Test Team", "Opponent Team", "sub-player")
              .build();

      var token = tokenHelper.issueAccessToken("sub-admin");

      var participants =
          Set.of(
              new CreateEventParticipantRequest(
                  ParticipantRole.PRIMARY,
                  Side.OURS,
                  scenario.getUser("sub-player").getId(),
                  null),
              new CreateEventParticipantRequest(
                  ParticipantRole.SECONDARY,
                  Side.OPPONENT,
                  null,
                  10)
            );

      var request =
          CreateEventRequest.builder()
              .kind(EventKind.TURNOVER)
              .clockSeconds(2700)
              .turnoverReason(TurnoverReason.BALL_STEAL)
              .participants(participants)
              .build();

      ResponseEntity<EventDto> response =
          eventTestClient.postEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              request);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
      assertThat(response.getBody()).isNotNull();
      assertThat(response.getBody().getKind()).isEqualTo(EventKind.TURNOVER);

      assertThat(eventRepository.findAll()).hasSize(1);
      var event =
          eventRepository
              .findByIdAndMatchId(response.getBody().getId(), scenario.matches().getFirst().getId())
              .orElseThrow();
      assertThat(event.getKind()).isEqualTo(EventKind.TURNOVER);
      assertThat(event.getClockSeconds()).isEqualTo(2700);
      assertThat(event.getTurnoverReason()).isEqualTo(TurnoverReason.BALL_STEAL);

      assertThat(event.getParticipants()).hasSize(2);
      var primaryParticipant =
          event.getParticipants().stream()
              .filter(p -> p.getRole() == ParticipantRole.PRIMARY)
              .findFirst()
              .orElseThrow();
      assertThat(primaryParticipant.getSide()).isEqualTo(Side.OURS);
      assertThat(primaryParticipant.getUser().getSub()).isEqualTo("sub-player");
      var secondaryParticipant = 
            event.getParticipants().stream()
              .filter(p -> p.getRole() == ParticipantRole.SECONDARY)
              .findFirst()
              .orElseThrow();
      assertThat(secondaryParticipant.getSide()).isEqualTo(Side.OPPONENT);
      assertThat(secondaryParticipant.getOpponentShirtNumber()).isEqualTo(10);
    }

    @Test
    void shouldCreateOneVOneEventWhenAllRequiredFieldsProvided() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createUser("sub-player")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .addMember("sub-player", InstitutionRole.MEMBER)
              .createTeam("Test Team")
              .addTeamMember("Test Team", "sub-player", 10, TeamRole.PLAYER)
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createAssignment("Test Team", "Opponent Team", "sub-player")
              .build();

      var token = tokenHelper.issueAccessToken("sub-admin");

      var participants =
          Set.of(
              new CreateEventParticipantRequest(
                  ParticipantRole.PRIMARY, Side.OURS, scenario.getUser("sub-player").getId(), null),
              new CreateEventParticipantRequest(ParticipantRole.SECONDARY, Side.OPPONENT, null, 7));

      var request =
          CreateEventRequest.builder()
              .kind(EventKind.ONE_V_ONE)
              .clockSeconds(2700)
              .actionSuccessful(true)
              .participants(participants)
              .build();

      ResponseEntity<EventDto> response =
          eventTestClient.postEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              request);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
      assertThat(response.getBody()).isNotNull();
      assertThat(response.getBody().getKind()).isEqualTo(EventKind.ONE_V_ONE);
      assertThat(response.getBody().getClockSeconds()).isEqualTo(2700);

      assertThat(eventRepository.findAll()).hasSize(1);
      var event =
          eventRepository
              .findByIdAndMatchId(response.getBody().getId(), scenario.matches().getFirst().getId())
              .orElseThrow();
      assertThat(event.getKind()).isEqualTo(EventKind.ONE_V_ONE);
      assertThat(event.getClockSeconds()).isEqualTo(2700);
      assertThat(event.getActionSuccessful()).isTrue();

      assertThat(event.getParticipants()).hasSize(2);
      var primaryParticipant =
          event.getParticipants().stream()
              .filter(p -> p.getRole() == ParticipantRole.PRIMARY)
              .findFirst()
              .orElseThrow();
      assertThat(primaryParticipant.getSide()).isEqualTo(Side.OURS);
      assertThat(primaryParticipant.getUser().getSub()).isEqualTo("sub-player");

      var secondaryParticipant =
          event.getParticipants().stream()
              .filter(p -> p.getRole() == ParticipantRole.SECONDARY)
              .findFirst()
              .orElseThrow();
      assertThat(secondaryParticipant.getSide()).isEqualTo(Side.OPPONENT);
      assertThat(secondaryParticipant.getUser()).isNull();
      assertThat(secondaryParticipant.getOpponentShirtNumber()).isEqualTo(7);
    }

    @Test
    void shouldCreateBlockEventWhenAllRequiredFieldsProvided() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createUser("sub-player")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .addMember("sub-player", InstitutionRole.MEMBER)
              .createTeam("Test Team")
              .addTeamMember("Test Team", "sub-player", 10, TeamRole.PLAYER)
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createAssignment("Test Team", "Opponent Team", "sub-player")
              .build();

      var token = tokenHelper.issueAccessToken("sub-admin");

      var participants =
          Set.of(
              new CreateEventParticipantRequest(
                  ParticipantRole.PRIMARY, Side.OURS, scenario.getUser("sub-player").getId(), null),
              new CreateEventParticipantRequest(ParticipantRole.SECONDARY, Side.OPPONENT, null, 7));

      var request =
          CreateEventRequest.builder()
              .kind(EventKind.BLOCK)
              .clockSeconds(2700)
              .actionSuccessful(true)
              .participants(participants)
              .build();

      ResponseEntity<EventDto> response =
          eventTestClient.postEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              request);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
      assertThat(response.getBody()).isNotNull();
      assertThat(response.getBody().getKind()).isEqualTo(EventKind.BLOCK);
      assertThat(response.getBody().getClockSeconds()).isEqualTo(2700);

      assertThat(eventRepository.findAll()).hasSize(1);
      var event =
          eventRepository
              .findByIdAndMatchId(response.getBody().getId(), scenario.matches().getFirst().getId())
              .orElseThrow();
      assertThat(event.getKind()).isEqualTo(EventKind.BLOCK);
      assertThat(event.getClockSeconds()).isEqualTo(2700);
      assertThat(event.getActionSuccessful()).isTrue();

      assertThat(event.getParticipants()).hasSize(2);
      var primaryParticipant =
          event.getParticipants().stream()
              .filter(p -> p.getRole() == ParticipantRole.PRIMARY)
              .findFirst()
              .orElseThrow();
      assertThat(primaryParticipant.getSide()).isEqualTo(Side.OURS);
      assertThat(primaryParticipant.getUser().getSub()).isEqualTo("sub-player");

      var secondaryParticipant =
          event.getParticipants().stream()
              .filter(p -> p.getRole() == ParticipantRole.SECONDARY)
              .findFirst()
              .orElseThrow();
      assertThat(secondaryParticipant.getSide()).isEqualTo(Side.OPPONENT);
      assertThat(secondaryParticipant.getUser()).isNull();
      assertThat(secondaryParticipant.getOpponentShirtNumber()).isEqualTo(7);
    }

    @Test
    void shouldReturnForbiddenWhenInstitutionMemberTriesToCreateEvent() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-member")
              .createInstitution("Test Institution")
              .addMember("sub-member", InstitutionRole.MEMBER)
              .createTeam("Test Team")
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .build();

      var token = tokenHelper.issueAccessToken("sub-member");
      var request =
          CreateEventRequest.builder()
              .kind(EventKind.TIMEOUT)
              .clockSeconds(2700)
              .side(Side.OURS)
              .build();

      ResponseEntity<EventDto> response =
          eventTestClient.postEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              request);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void shouldReturnNotFoundWhenUserNotInInstitution() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .createTeam("Test Team")
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createUser("sub-outsider")
              .build();

      var token = tokenHelper.issueAccessToken("sub-outsider");
      var request =
          CreateEventRequest.builder()
              .kind(EventKind.TIMEOUT)
              .clockSeconds(2700)
              .side(Side.OURS)
              .build();

      ResponseEntity<EventDto> response =
          eventTestClient.postEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              request);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnNotFoundWhenInstitutionDoesNotExist() {
      factory.newScenario().createUser("sub-user").build();

      var token = tokenHelper.issueAccessToken("sub-user");
      var request =
          CreateEventRequest.builder()
              .kind(EventKind.TIMEOUT)
              .clockSeconds(2700)
              .side(Side.OURS)
              .build();

      ResponseEntity<EventDto> response = eventTestClient.postEvent(token, 999L, 1L, 1L, request);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnNotFoundWhenTeamDoesNotExist() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .build();

      var token = tokenHelper.issueAccessToken("sub-admin");
      var request =
          CreateEventRequest.builder()
              .kind(EventKind.TIMEOUT)
              .clockSeconds(2700)
              .side(Side.OURS)
              .build();

      ResponseEntity<EventDto> response =
          eventTestClient.postEvent(token, scenario.institution().getId(), 999L, 1L, request);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnNotFoundWhenMatchDoesNotExist() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .createTeam("Test Team")
              .build();

      var token = tokenHelper.issueAccessToken("sub-admin");
      var request =
          CreateEventRequest.builder()
              .kind(EventKind.TIMEOUT)
              .clockSeconds(2700)
              .side(Side.OURS)
              .build();

      ResponseEntity<EventDto> response =
          eventTestClient.postEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              999L,
              request);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Nested
    class ValidationTests {

      @Test
      void shouldReturnBadRequestWhenEventKindIsNull() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin")
                .createInstitution("Test Institution")
                .addMember("sub-admin", InstitutionRole.ADMIN)
                .createTeam("Test Team")
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin");
        var request =
            CreateEventRequest.builder().kind(null).clockSeconds(2700).side(Side.OURS).build();

        ResponseEntity<EventDto> response =
            eventTestClient.postEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      @Test
      void shouldReturnBadRequestWhenClockSecondsIsNull() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin")
                .createInstitution("Test Institution")
                .addMember("sub-admin", InstitutionRole.ADMIN)
                .createTeam("Test Team")
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin");
        var request =
            CreateEventRequest.builder()
                .kind(EventKind.TIMEOUT)
                .clockSeconds(null)
                .side(Side.OURS)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.postEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      @Test
      void shouldReturnBadRequestWhenTimeoutEventMissingSide() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin")
                .createInstitution("Test Institution")
                .addMember("sub-admin", InstitutionRole.ADMIN)
                .createTeam("Test Team")
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin");
        var request =
            CreateEventRequest.builder()
                .kind(EventKind.TIMEOUT)
                .clockSeconds(2700)
                .side(null)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.postEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      @Test
      void shouldReturnBadRequestWhenShotEventMissingParticipants() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin")
                .createInstitution("Test Institution")
                .addMember("sub-admin", InstitutionRole.ADMIN)
                .createTeam("Test Team")
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin");

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.SHOT)
                .clockSeconds(2700)
                .shotResult(ShotResult.CENTER)
                .shotZone(Zone.INTERIOR_CENTER)
                .shotConverted(true)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.postEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      @Test
      void shouldReturnBadRequestWhenShotEventMissingShotResult() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin")
                .createUser("sub-player")
                .createInstitution("Test Institution")
                .addMember("sub-admin", InstitutionRole.ADMIN)
                .addMember("sub-player", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "sub-player", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin");

        var participants =
            Set.of(
                new CreateEventParticipantRequest(
                    ParticipantRole.PRIMARY,
                    Side.OURS,
                    scenario.getUser("sub-player").getId(),
                    null),
                new CreateEventParticipantRequest(
                    ParticipantRole.SECONDARY, Side.OPPONENT, null, 7));

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.SHOT)
                .clockSeconds(2700)
                .shotZone(Zone.INTERIOR_CENTER)
                .shotConverted(true)
                .participants(participants)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.postEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      @Test
      void shouldReturnBadRequestWhenSanctionEventMissingSanction() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin")
                .createUser("sub-player")
                .createInstitution("Test Institution")
                .addMember("sub-admin", InstitutionRole.ADMIN)
                .addMember("sub-player", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "sub-player", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin");

        var participants =
            Set.of(
                new CreateEventParticipantRequest(
                    ParticipantRole.PRIMARY,
                    Side.OURS,
                    scenario.getUser("sub-player").getId(),
                    null));

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.SANCTION)
                .clockSeconds(2700)
                .participants(participants)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.postEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      @Test
      void shouldReturnBadRequestWhenFoulEventMissingFoulType() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin")
                .createUser("sub-player")
                .createInstitution("Test Institution")
                .addMember("sub-admin", InstitutionRole.ADMIN)
                .addMember("sub-player", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "sub-player", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin");

        var participants =
            Set.of(
                new CreateEventParticipantRequest(
                    ParticipantRole.PRIMARY,
                    Side.OURS,
                    scenario.getUser("sub-player").getId(),
                    null));

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.FOUL)
                .clockSeconds(2700)
                .participants(participants)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.postEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      @Test
      void shouldReturnBadRequestWhenSubstitutionEventHasWrongNumberOfParticipants() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin")
                .createUser("sub-player")
                .createInstitution("Test Institution")
                .addMember("sub-admin", InstitutionRole.ADMIN)
                .addMember("sub-player", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "sub-player", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin");

        var participants =
            Set.of(
                new CreateEventParticipantRequest(
                    ParticipantRole.PRIMARY,
                    Side.OURS,
                    scenario.getUser("sub-player").getId(),
                    null));

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.SUBSTITUTION)
                .clockSeconds(2700)
                .participants(participants)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.postEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      @Test
      void shouldReturnBadRequestWhenTurnoverEventMissingTurnoverReason() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin")
                .createUser("sub-player")
                .createInstitution("Test Institution")
                .addMember("sub-admin", InstitutionRole.ADMIN)
                .addMember("sub-player", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "sub-player", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin");

        var participants =
            Set.of(
                new CreateEventParticipantRequest(
                    ParticipantRole.PRIMARY,
                    Side.OURS,
                    scenario.getUser("sub-player").getId(),
                    null));

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.TURNOVER)
                .clockSeconds(2700)
                .participants(participants)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.postEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      // SHOT EVENT VALIDATION TESTS
      @Test
      void shouldReturnBadRequestWhenShotEventMissingShotZone() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin-shot-zone")
                .createUser("sub-player-shot-zone")
                .createInstitution("Test Institution")
                .addMember("sub-admin-shot-zone", InstitutionRole.ADMIN)
                .addMember("sub-player-shot-zone", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "sub-player-shot-zone", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin-shot-zone");

        var participants =
            Set.of(
                new CreateEventParticipantRequest(
                    ParticipantRole.PRIMARY,
                    Side.OURS,
                    scenario.getUser("sub-player-shot-zone").getId(),
                    null),
                new CreateEventParticipantRequest(
                    ParticipantRole.SECONDARY, Side.OPPONENT, null, 7));

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.SHOT)
                .clockSeconds(2700)
                .shotResult(ShotResult.CENTER)
                .shotConverted(true)
                .participants(participants)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.postEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      @Test
      void shouldReturnBadRequestWhenShotEventMissingShotConverted() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin-shot-converted")
                .createUser("sub-player-shot-converted")
                .createInstitution("Test Institution")
                .addMember("sub-admin-shot-converted", InstitutionRole.ADMIN)
                .addMember("sub-player-shot-converted", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "sub-player-shot-converted", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin-shot-converted");

        var participants =
            Set.of(
                new CreateEventParticipantRequest(
                    ParticipantRole.PRIMARY,
                    Side.OURS,
                    scenario.getUser("sub-player-shot-converted").getId(),
                    null),
                new CreateEventParticipantRequest(
                    ParticipantRole.SECONDARY, Side.OPPONENT, null, 7));

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.SHOT)
                .clockSeconds(2700)
                .shotResult(ShotResult.CENTER)
                .shotZone(Zone.INTERIOR_CENTER)
                .participants(participants)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.postEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      @Test
      void shouldReturnBadRequestWhenShotEventHasWrongParticipantSides() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin-shot-sides")
                .createUser("sub-player1-shot-sides")
                .createUser("sub-player2-shot-sides")
                .createInstitution("Test Institution")
                .addMember("sub-admin-shot-sides", InstitutionRole.ADMIN)
                .addMember("sub-player1-shot-sides", InstitutionRole.MEMBER)
                .addMember("sub-player2-shot-sides", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "sub-player1-shot-sides", 10, TeamRole.PLAYER)
                .addTeamMember("Test Team", "sub-player2-shot-sides", 11, TeamRole.PLAYER)
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin-shot-sides");

        var participants =
            Set.of(
                new CreateEventParticipantRequest(
                    ParticipantRole.PRIMARY,
                    Side.OURS,
                    scenario.getUser("sub-player1-shot-sides").getId(),
                    null),
                new CreateEventParticipantRequest(
                    ParticipantRole.SECONDARY,
                    Side.OURS,
                    scenario.getUser("sub-player2-shot-sides").getId(),
                    null));

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.SHOT)
                .clockSeconds(2700)
                .shotResult(ShotResult.CENTER)
                .shotZone(Zone.INTERIOR_CENTER)
                .shotConverted(true)
                .participants(participants)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.postEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      @Test
      void shouldReturnBadRequestWhenShotEventHasWrongParticipantRoles() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin-shot-roles")
                .createUser("sub-player-shot-roles")
                .createInstitution("Test Institution")
                .addMember("sub-admin-shot-roles", InstitutionRole.ADMIN)
                .addMember("sub-player-shot-roles", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "sub-player-shot-roles", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin-shot-roles");

        var participants =
            Set.of(
                new CreateEventParticipantRequest(
                    ParticipantRole.PRIMARY,
                    Side.OURS,
                    scenario.getUser("sub-player-shot-roles").getId(),
                    null),
                new CreateEventParticipantRequest(
                    ParticipantRole.PRIMARY, Side.OPPONENT, null, 7));

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.SHOT)
                .clockSeconds(2700)
                .shotResult(ShotResult.CENTER)
                .shotZone(Zone.INTERIOR_CENTER)
                .shotConverted(true)
                .participants(participants)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.postEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      // SANCTION EVENT VALIDATION TESTS
      @Test
      void shouldReturnBadRequestWhenSanctionEventHasWrongNumberOfParticipants() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin-sanction-count")
                .createUser("sub-player1-sanction-count")
                .createUser("sub-player2-sanction-count")
                .createInstitution("Test Institution")
                .addMember("sub-admin-sanction-count", InstitutionRole.ADMIN)
                .addMember("sub-player1-sanction-count", InstitutionRole.MEMBER)
                .addMember("sub-player2-sanction-count", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "sub-player1-sanction-count", 10, TeamRole.PLAYER)
                .addTeamMember("Test Team", "sub-player2-sanction-count", 11, TeamRole.PLAYER)
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin-sanction-count");

        var participants =
            Set.of(
                new CreateEventParticipantRequest(
                    ParticipantRole.PRIMARY,
                    Side.OURS,
                    scenario.getUser("sub-player1-sanction-count").getId(),
                    null),
                new CreateEventParticipantRequest(
                    ParticipantRole.SECONDARY,
                    Side.OURS,
                    scenario.getUser("sub-player2-sanction-count").getId(),
                    null));

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.SANCTION)
                .clockSeconds(2700)
                .sanction(Sanction.YELLOW)
                .participants(participants)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.postEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      @Test
      void shouldReturnBadRequestWhenSanctionEventParticipantNotPrimary() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin-sanction-role")
                .createUser("sub-player-sanction-role")
                .createInstitution("Test Institution")
                .addMember("sub-admin-sanction-role", InstitutionRole.ADMIN)
                .addMember("sub-player-sanction-role", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "sub-player-sanction-role", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin-sanction-role");

        var participants =
            Set.of(
                new CreateEventParticipantRequest(
                    ParticipantRole.SECONDARY,
                    Side.OURS,
                    scenario.getUser("sub-player-sanction-role").getId(),
                    null));

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.SANCTION)
                .clockSeconds(2700)
                .sanction(Sanction.YELLOW)
                .participants(participants)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.postEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      // FOUL EVENT VALIDATION TESTS - Simple Fouls
      @Test
      void shouldReturnBadRequestWhenSimpleFoulHasWrongNumberOfParticipants() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin-simple-foul")
                .createUser("sub-player1-simple-foul")
                .createUser("sub-player2-simple-foul")
                .createInstitution("Test Institution")
                .addMember("sub-admin-simple-foul", InstitutionRole.ADMIN)
                .addMember("sub-player1-simple-foul", InstitutionRole.MEMBER)
                .addMember("sub-player2-simple-foul", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "sub-player1-simple-foul", 10, TeamRole.PLAYER)
                .addTeamMember("Test Team", "sub-player2-simple-foul", 11, TeamRole.PLAYER)
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin-simple-foul");

        var participants =
            Set.of(
                new CreateEventParticipantRequest(
                    ParticipantRole.PRIMARY,
                    Side.OURS,
                    scenario.getUser("sub-player1-simple-foul").getId(),
                    null),
                new CreateEventParticipantRequest(
                    ParticipantRole.SECONDARY,
                    Side.OURS,
                    scenario.getUser("sub-player2-simple-foul").getId(),
                    null));

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.FOUL)
                .clockSeconds(2700)
                .foulType(FoulType.WALKING)
                .participants(participants)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.postEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      @Test
      void shouldReturnBadRequestWhenSimpleFoulParticipantNotPrimary() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin-simple-foul-role")
                .createUser("sub-player-simple-foul-role")
                .createInstitution("Test Institution")
                .addMember("sub-admin-simple-foul-role", InstitutionRole.ADMIN)
                .addMember("sub-player-simple-foul-role", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "sub-player-simple-foul-role", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin-simple-foul-role");

        var participants =
            Set.of(
                new CreateEventParticipantRequest(
                    ParticipantRole.SECONDARY,
                    Side.OURS,
                    scenario.getUser("sub-player-simple-foul-role").getId(),
                    null));

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.FOUL)
                .clockSeconds(2700)
                .foulType(FoulType.DOUBLE_DRIBBLE)
                .participants(participants)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.postEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      // FOUL EVENT VALIDATION TESTS - Complex Fouls
      @Test
      void shouldReturnBadRequestWhenComplexFoulHasWrongNumberOfParticipants() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin-complex-foul")
                .createUser("sub-player-complex-foul")
                .createInstitution("Test Institution")
                .addMember("sub-admin-complex-foul", InstitutionRole.ADMIN)
                .addMember("sub-player-complex-foul", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "sub-player-complex-foul", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin-complex-foul");

        var participants =
            Set.of(
                new CreateEventParticipantRequest(
                    ParticipantRole.PRIMARY,
                    Side.OURS,
                    scenario.getUser("sub-player-complex-foul").getId(),
                    null));

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.FOUL)
                .clockSeconds(2700)
                .foulType(FoulType.FOUL)
                .participants(participants)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.postEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      @Test
      void shouldReturnBadRequestWhenComplexFoulHasWrongParticipantSides() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin-complex-foul-sides")
                .createUser("sub-player1-complex-foul-sides")
                .createUser("sub-player2-complex-foul-sides")
                .createInstitution("Test Institution")
                .addMember("sub-admin-complex-foul-sides", InstitutionRole.ADMIN)
                .addMember("sub-player1-complex-foul-sides", InstitutionRole.MEMBER)
                .addMember("sub-player2-complex-foul-sides", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "sub-player1-complex-foul-sides", 10, TeamRole.PLAYER)
                .addTeamMember("Test Team", "sub-player2-complex-foul-sides", 11, TeamRole.PLAYER)
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin-complex-foul-sides");

        var participants =
            Set.of(
                new CreateEventParticipantRequest(
                    ParticipantRole.PRIMARY,
                    Side.OURS,
                    scenario.getUser("sub-player1-complex-foul-sides").getId(),
                    null),
                new CreateEventParticipantRequest(
                    ParticipantRole.SECONDARY,
                    Side.OURS,
                    scenario.getUser("sub-player2-complex-foul-sides").getId(),
                    null));

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.FOUL)
                .clockSeconds(2700)
                .foulType(FoulType.PENALTY)
                .participants(participants)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.postEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      @Test
      void shouldReturnBadRequestWhenComplexFoulHasWrongParticipantRoles() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin-complex-foul-roles")
                .createUser("sub-player-complex-foul-roles")
                .createInstitution("Test Institution")
                .addMember("sub-admin-complex-foul-roles", InstitutionRole.ADMIN)
                .addMember("sub-player-complex-foul-roles", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "sub-player-complex-foul-roles", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin-complex-foul-roles");

        var participants =
            Set.of(
                new CreateEventParticipantRequest(
                    ParticipantRole.PRIMARY,
                    Side.OURS,
                    scenario.getUser("sub-player-complex-foul-roles").getId(),
                    null),
                new CreateEventParticipantRequest(
                    ParticipantRole.PRIMARY, Side.OPPONENT, null, 7));

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.FOUL)
                .clockSeconds(2700)
                .foulType(FoulType.FOUL)
                .participants(participants)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.postEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      // SUBSTITUTION EVENT VALIDATION TESTS
      @Test
      void shouldReturnBadRequestWhenSubstitutionParticipantsFromDifferentSides() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin-substitution-sides")
                .createUser("sub-player-substitution-sides")
                .createInstitution("Test Institution")
                .addMember("sub-admin-substitution-sides", InstitutionRole.ADMIN)
                .addMember("sub-player-substitution-sides", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "sub-player-substitution-sides", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin-substitution-sides");

        var participants =
            Set.of(
                new CreateEventParticipantRequest(
                    ParticipantRole.PRIMARY,
                    Side.OURS,
                    scenario.getUser("sub-player-substitution-sides").getId(),
                    null),
                new CreateEventParticipantRequest(
                    ParticipantRole.SECONDARY, Side.OPPONENT, null, 7));

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.SUBSTITUTION)
                .clockSeconds(2700)
                .participants(participants)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.postEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      @Test
      void shouldReturnBadRequestWhenSubstitutionHasWrongParticipantRoles() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin-substitution-roles")
                .createUser("sub-player1-substitution-roles")
                .createUser("sub-player2-substitution-roles")
                .createInstitution("Test Institution")
                .addMember("sub-admin-substitution-roles", InstitutionRole.ADMIN)
                .addMember("sub-player1-substitution-roles", InstitutionRole.MEMBER)
                .addMember("sub-player2-substitution-roles", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "sub-player1-substitution-roles", 10, TeamRole.PLAYER)
                .addTeamMember("Test Team", "sub-player2-substitution-roles", 11, TeamRole.PLAYER)
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin-substitution-roles");

        var participants =
            Set.of(
                new CreateEventParticipantRequest(
                    ParticipantRole.PRIMARY,
                    Side.OURS,
                    scenario.getUser("sub-player1-substitution-roles").getId(),
                    null),
                new CreateEventParticipantRequest(
                    ParticipantRole.PRIMARY,
                    Side.OURS,
                    scenario.getUser("sub-player2-substitution-roles").getId(),
                    null));

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.SUBSTITUTION)
                .clockSeconds(2700)
                .participants(participants)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.postEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      // TURNOVER EVENT VALIDATION TESTS
      @Test
      void shouldReturnBadRequestWhenSimpleTurnoverEventHasWrongNumberOfParticipants() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin-turnover-count")
                .createUser("sub-player1-turnover-count")
                .createUser("sub-player2-turnover-count")
                .createInstitution("Test Institution")
                .addMember("sub-admin-turnover-count", InstitutionRole.ADMIN)
                .addMember("sub-player1-turnover-count", InstitutionRole.MEMBER)
                .addMember("sub-player2-turnover-count", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "sub-player1-turnover-count", 10, TeamRole.PLAYER)
                .addTeamMember("Test Team", "sub-player2-turnover-count", 11, TeamRole.PLAYER)
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin-turnover-count");

        var participants =
            Set.of(
                new CreateEventParticipantRequest(
                    ParticipantRole.PRIMARY,
                    Side.OURS,
                    scenario.getUser("sub-player1-turnover-count").getId(),
                    null),
                new CreateEventParticipantRequest(
                    ParticipantRole.SECONDARY,
                    Side.OURS,
                    scenario.getUser("sub-player2-turnover-count").getId(),
                    null));

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.TURNOVER)
                .clockSeconds(2700)
                .turnoverReason(TurnoverReason.BAD_PASS)
                .participants(participants)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.postEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      @Test
      void shouldReturnBadRequestWhenSimpleTurnoverEventParticipantNotPrimary() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin-turnover-role")
                .createUser("sub-player-turnover-role")
                .createInstitution("Test Institution")
                .addMember("sub-admin-turnover-role", InstitutionRole.ADMIN)
                .addMember("sub-player-turnover-role", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "sub-player-turnover-role", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin-turnover-role");

        var participants =
            Set.of(
                new CreateEventParticipantRequest(
                    ParticipantRole.SECONDARY,
                    Side.OURS,
                    scenario.getUser("sub-player-turnover-role").getId(),
                    null));

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.TURNOVER)
                .clockSeconds(2700)
                .turnoverReason(TurnoverReason.BAD_CONTROL)
                .participants(participants)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.postEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }


      // PASSIVE FOUL VALIDATION TESTS (Should succeed with no participants)
      @Test
      void shouldCreatePassiveFoulWithNoParticipants() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin-passive")
                .createInstitution("Test Institution")
                .addMember("sub-admin-passive", InstitutionRole.ADMIN)
                .createTeam("Test Team")
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin-passive");

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.FOUL)
                .clockSeconds(2700)
                .foulType(FoulType.PASSIVE)
                .side(Side.OPPONENT)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.postEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
      }
    }
  }

  @Nested
  class UpdateEvent {

    @Test
    void shouldUpdateTimeoutEventWhenInstitutionAdminUpdatesValidEvent() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .createTeam("Test Team")
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createEvent("Test Team", "Opponent Team", EventKind.TIMEOUT, 1800, Side.OURS)
              .build();

      var token = tokenHelper.issueAccessToken("sub-admin");
      var eventId = scenario.events().getFirst().getId();
      var request =
          CreateEventRequest.builder()
              .kind(EventKind.TIMEOUT)
              .clockSeconds(2700)
              .side(Side.OPPONENT)
              .build();

      ResponseEntity<EventDto> response =
          eventTestClient.putEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              eventId,
              request);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
      assertThat(response.getBody()).isNotNull();
      assertThat(response.getBody().getId()).isEqualTo(eventId);
      assertThat(response.getBody().getKind()).isEqualTo(EventKind.TIMEOUT);
      assertThat(response.getBody().getClockSeconds()).isEqualTo(2700);

      assertThat(eventRepository.findAll()).hasSize(1);
      var event =
          eventRepository
              .findByIdAndMatchId(eventId, scenario.matches().getFirst().getId())
              .orElseThrow();
      assertThat(event.getKind()).isEqualTo(EventKind.TIMEOUT);
      assertThat(event.getClockSeconds()).isEqualTo(2700);
      assertThat(event.getSide()).isEqualTo(Side.OPPONENT);
    }

    @Test
    void shouldUpdateShotEventWhenInstitutionAdminUpdatesValidEvent() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createUser("sub-player")
              .createUser("sub-player2")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .addMember("sub-player", InstitutionRole.MEMBER)
              .addMember("sub-player2", InstitutionRole.MEMBER)
              .createTeam("Test Team")
              .addTeamMember("Test Team", "sub-player", 10, TeamRole.PLAYER)
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createAssignment("Test Team", "Opponent Team", "sub-player")
              .createAssignment("Test Team", "Opponent Team", "sub-player2")
              .createEvent("Test Team", "Opponent Team", EventKind.SHOT, 1800, Side.OURS, "sub-player2")
              .build();

      var token = tokenHelper.issueAccessToken("sub-admin");
      var eventId = scenario.events().getFirst().getId();

      var participants =
          Set.of(
              new CreateEventParticipantRequest(
                  ParticipantRole.PRIMARY, Side.OURS, scenario.getUser("sub-player2").getId(), null),
              new CreateEventParticipantRequest(ParticipantRole.SECONDARY, Side.OPPONENT, null, 7));

      var request =
          CreateEventRequest.builder()
              .kind(EventKind.SHOT)
              .clockSeconds(3300)
              .shotResult(ShotResult.CENTER_RIGHT)
              .shotZone(Zone.INTERIOR_CENTER)
              .shotConverted(false)
              .participants(participants)
              .build();

      ResponseEntity<EventDto> response =
          eventTestClient.putEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              eventId,
              request);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
      assertThat(response.getBody()).isNotNull();
      assertThat(response.getBody().getId()).isEqualTo(eventId);
      assertThat(response.getBody().getKind()).isEqualTo(EventKind.SHOT);
      assertThat(response.getBody().getClockSeconds()).isEqualTo(3300);
      assertThat(response.getBody().getShotResult()).isEqualTo(ShotResult.CENTER_RIGHT);
      assertThat(response.getBody().getShotZone()).isEqualTo(Zone.INTERIOR_CENTER);
      assertThat(response.getBody().getShotConverted()).isFalse();

      assertThat(eventRepository.findAll()).hasSize(1);
      var event =
          eventRepository
              .findByIdAndMatchId(eventId, scenario.matches().getFirst().getId())
              .orElseThrow();
      assertThat(event.getKind()).isEqualTo(EventKind.SHOT);
      assertThat(event.getClockSeconds()).isEqualTo(3300);
      assertThat(event.getShotResult()).isEqualTo(ShotResult.CENTER_RIGHT);
      assertThat(event.getShotZone()).isEqualTo(Zone.INTERIOR_CENTER);
      assertThat(event.getShotConverted()).isFalse();

      assertThat(event.getParticipants()).hasSize(2);
      var primaryParticipant =
          event.getParticipants().stream()
              .filter(p -> p.getRole() == ParticipantRole.PRIMARY)
              .findFirst()
              .orElseThrow();
      assertThat(primaryParticipant.getSide()).isEqualTo(Side.OURS);
      assertThat(primaryParticipant.getUser().getSub()).isEqualTo("sub-player2");

      var secondaryParticipant =
          event.getParticipants().stream()
              .filter(p -> p.getRole() == ParticipantRole.SECONDARY)
              .findFirst()
              .orElseThrow();
      assertThat(secondaryParticipant.getSide()).isEqualTo(Side.OPPONENT);
      assertThat(secondaryParticipant.getUser()).isNull();
      assertThat(secondaryParticipant.getOpponentShirtNumber()).isEqualTo(7);
    }

    @Test
    void shouldReturnForbiddenWhenInstitutionMemberTriesToUpdateEvent() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-member")
              .createInstitution("Test Institution")
              .addMember("sub-member", InstitutionRole.MEMBER)
              .createTeam("Test Team")
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createEvent("Test Team", "Opponent Team", EventKind.TIMEOUT, 1800, Side.OURS)
              .build();

      var token = tokenHelper.issueAccessToken("sub-member");
      var eventId = scenario.events().getFirst().getId();
      var request =
          CreateEventRequest.builder()
              .kind(EventKind.TIMEOUT)
              .clockSeconds(2700)
              .side(Side.OPPONENT)
              .build();

      ResponseEntity<EventDto> response =
          eventTestClient.putEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              eventId,
              request);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void shouldReturnNotFoundWhenUserNotInInstitution() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .createTeam("Test Team")
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createEvent("Test Team", "Opponent Team", EventKind.TIMEOUT, 1800, Side.OURS)
              .createUser("sub-outsider")
              .build();

      var token = tokenHelper.issueAccessToken("sub-outsider");
      var eventId = scenario.events().getFirst().getId();
      var request =
          CreateEventRequest.builder()
              .kind(EventKind.TIMEOUT)
              .clockSeconds(2700)
              .side(Side.OPPONENT)
              .build();

      ResponseEntity<EventDto> response =
          eventTestClient.putEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              eventId,
              request);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnNotFoundWhenInstitutionDoesNotExist() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .createTeam("Test Team")
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createEvent("Test Team", "Opponent Team", EventKind.TIMEOUT, 1800, Side.OURS)
              .build();

      var token = tokenHelper.issueAccessToken("sub-admin");
      var eventId = scenario.events().getFirst().getId();
      var request =
          CreateEventRequest.builder()
              .kind(EventKind.TIMEOUT)
              .clockSeconds(2700)
              .side(Side.OPPONENT)
              .build();

      ResponseEntity<EventDto> response =
          eventTestClient.putEvent(token, 999L, 1L, 1L, eventId, request);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnNotFoundWhenTeamDoesNotExist() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .createTeam("Test Team")
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createEvent("Test Team", "Opponent Team", EventKind.TIMEOUT, 1800, Side.OURS)
              .build();

      var token = tokenHelper.issueAccessToken("sub-admin");
      var eventId = scenario.events().getFirst().getId();
      var request =
          CreateEventRequest.builder()
              .kind(EventKind.TIMEOUT)
              .clockSeconds(2700)
              .side(Side.OPPONENT)
              .build();

      ResponseEntity<EventDto> response =
          eventTestClient.putEvent(token, scenario.institution().getId(), 999L, 1L, eventId, request);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnNotFoundWhenMatchDoesNotExist() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .createTeam("Test Team")
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createEvent("Test Team", "Opponent Team", EventKind.TIMEOUT, 1800, Side.OURS)
              .build();

      var token = tokenHelper.issueAccessToken("sub-admin");
      var eventId = scenario.events().getFirst().getId();
      var request =
          CreateEventRequest.builder()
              .kind(EventKind.TIMEOUT)
              .clockSeconds(2700)
              .side(Side.OPPONENT)
              .build();

      ResponseEntity<EventDto> response =
          eventTestClient.putEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              999L,
              eventId,
              request);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnNotFoundWhenEventDoesNotExist() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .createTeam("Test Team")
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .build();

      var token = tokenHelper.issueAccessToken("sub-admin");
      var request =
          CreateEventRequest.builder()
              .kind(EventKind.TIMEOUT)
              .clockSeconds(2700)
              .side(Side.OPPONENT)
              .build();

      ResponseEntity<EventDto> response =
          eventTestClient.putEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              999L,
              request);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Nested
    class ValidationTests {

      @Test
      void shouldReturnBadRequestWhenEventKindIsNull() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin")
                .createInstitution("Test Institution")
                .addMember("sub-admin", InstitutionRole.ADMIN)
                .createTeam("Test Team")
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .createEvent("Test Team", "Opponent Team", EventKind.TIMEOUT, 1800, Side.OURS)
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin");
        var eventId = scenario.events().getFirst().getId();
        var request =
            CreateEventRequest.builder().kind(null).clockSeconds(2700).side(Side.OPPONENT).build();

        ResponseEntity<EventDto> response =
            eventTestClient.putEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                eventId,
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      @Test
      void shouldReturnBadRequestWhenClockSecondsIsNull() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin")
                .createInstitution("Test Institution")
                .addMember("sub-admin", InstitutionRole.ADMIN)
                .createTeam("Test Team")
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .createEvent("Test Team", "Opponent Team", EventKind.TIMEOUT, 1800, Side.OURS)
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin");
        var eventId = scenario.events().getFirst().getId();
        var request =
            CreateEventRequest.builder()
                .kind(EventKind.TIMEOUT)
                .clockSeconds(null)
                .side(Side.OPPONENT)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.putEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                eventId,
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      @Test
      void shouldReturnBadRequestWhenTimeoutEventMissingSide() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin")
                .createInstitution("Test Institution")
                .addMember("sub-admin", InstitutionRole.ADMIN)
                .createTeam("Test Team")
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .createEvent("Test Team", "Opponent Team", EventKind.TIMEOUT, 1800, Side.OURS)
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin");
        var eventId = scenario.events().getFirst().getId();
        var request =
            CreateEventRequest.builder()
                .kind(EventKind.TIMEOUT)
                .clockSeconds(2700)
                .side(null)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.putEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                eventId,
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      @Test
      void shouldReturnBadRequestWhenShotEventMissingParticipants() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin")
                .createInstitution("Test Institution")
                .addMember("sub-admin", InstitutionRole.ADMIN)
                .createTeam("Test Team")
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .createEvent("Test Team", "Opponent Team", EventKind.SHOT, 1800, Side.OURS)
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin");
        var eventId = scenario.events().getFirst().getId();

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.SHOT)
                .clockSeconds(2700)
                .shotResult(ShotResult.CENTER)
                .shotZone(Zone.INTERIOR_CENTER)
                .shotConverted(true)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.putEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                eventId,
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      @Test
      void shouldReturnBadRequestWhenShotEventMissingShotResult() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin")
                .createUser("sub-player")
                .createInstitution("Test Institution")
                .addMember("sub-admin", InstitutionRole.ADMIN)
                .addMember("sub-player", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "sub-player", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .createAssignment("Test Team", "Opponent Team", "sub-player")
                .createEvent("Test Team", "Opponent Team", EventKind.SHOT, 1800, Side.OURS)
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin");
        var eventId = scenario.events().getFirst().getId();

        var participants =
            Set.of(
                new CreateEventParticipantRequest(
                    ParticipantRole.PRIMARY,
                    Side.OURS,
                    scenario.getUser("sub-player").getId(),
                    null),
                new CreateEventParticipantRequest(
                    ParticipantRole.SECONDARY, Side.OPPONENT, null, 7));

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.SHOT)
                .clockSeconds(2700)
                .shotZone(Zone.INTERIOR_CENTER)
                .shotConverted(true)
                .participants(participants)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.putEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                eventId,
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      @Test
      void shouldReturnBadRequestWhenSanctionEventMissingSanction() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin")
                .createUser("sub-player")
                .createInstitution("Test Institution")
                .addMember("sub-admin", InstitutionRole.ADMIN)
                .addMember("sub-player", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "sub-player", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .createAssignment("Test Team", "Opponent Team", "sub-player")
                .createEvent("Test Team", "Opponent Team", EventKind.SANCTION, 1800, Side.OURS)
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin");
        var eventId = scenario.events().getFirst().getId();

        var participants =
            Set.of(
                new CreateEventParticipantRequest(
                    ParticipantRole.PRIMARY,
                    Side.OURS,
                    scenario.getUser("sub-player").getId(),
                    null));

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.SANCTION)
                .clockSeconds(2700)
                .participants(participants)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.putEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                eventId,
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      @Test
      void shouldReturnBadRequestWhenFoulEventMissingFoulType() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin")
                .createUser("sub-player")
                .createInstitution("Test Institution")
                .addMember("sub-admin", InstitutionRole.ADMIN)
                .addMember("sub-player", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "sub-player", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .createAssignment("Test Team", "Opponent Team", "sub-player")
                .createEvent("Test Team", "Opponent Team", EventKind.FOUL, 1800, Side.OURS)
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin");
        var eventId = scenario.events().getFirst().getId();

        var participants =
            Set.of(
                new CreateEventParticipantRequest(
                    ParticipantRole.PRIMARY,
                    Side.OURS,
                    scenario.getUser("sub-player").getId(),
                    null));

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.FOUL)
                .clockSeconds(2700)
                .participants(participants)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.putEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                eventId,
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      @Test
      void shouldReturnBadRequestWhenSubstitutionEventHasWrongNumberOfParticipants() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin")
                .createUser("sub-player")
                .createInstitution("Test Institution")
                .addMember("sub-admin", InstitutionRole.ADMIN)
                .addMember("sub-player", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "sub-player", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .createEvent("Test Team", "Opponent Team", EventKind.SUBSTITUTION, 1800, Side.OURS)
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin");
        var eventId = scenario.events().getFirst().getId();

        var participants =
            Set.of(
                new CreateEventParticipantRequest(
                    ParticipantRole.PRIMARY,
                    Side.OURS,
                    scenario.getUser("sub-player").getId(),
                    null));

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.SUBSTITUTION)
                .clockSeconds(2700)
                .participants(participants)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.putEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                eventId,
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }

      @Test
      void shouldReturnBadRequestWhenTurnoverEventMissingTurnoverReason() {
        var scenario =
            factory
                .newScenario()
                .createUser("sub-admin")
                .createUser("sub-player")
                .createInstitution("Test Institution")
                .addMember("sub-admin", InstitutionRole.ADMIN)
                .addMember("sub-player", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "sub-player", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
                .createAssignment("Test Team", "Opponent Team", "sub-player")
                .createEvent("Test Team", "Opponent Team", EventKind.TURNOVER, 1800, Side.OURS)
                .build();

        var token = tokenHelper.issueAccessToken("sub-admin");
        var eventId = scenario.events().getFirst().getId();

        var participants =
            Set.of(
                new CreateEventParticipantRequest(
                    ParticipantRole.PRIMARY,
                    Side.OURS,
                    scenario.getUser("sub-player").getId(),
                    null));

        var request =
            CreateEventRequest.builder()
                .kind(EventKind.TURNOVER)
                .clockSeconds(2700)
                .participants(participants)
                .build();

        ResponseEntity<EventDto> response =
            eventTestClient.putEvent(
                token,
                scenario.institution().getId(),
                scenario.teams().getFirst().getId(),
                scenario.matches().getFirst().getId(),
                eventId,
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      }
    }
  }

  @Nested
  class GetEventById {

    @Test
    void shouldReturnEventWhenInstitutionMemberRequestsValidEvent() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-member")
              .createInstitution("Test Institution")
              .addMember("sub-member", InstitutionRole.MEMBER)
              .createTeam("Test Team")
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createEvent("Test Team", "Opponent Team", EventKind.TIMEOUT, 2700, Side.OURS)
              .build();

      var memberToken = tokenHelper.issueAccessToken("sub-member");
      Long eventId = scenario.events().getFirst().getId();

      ResponseEntity<EventDto> response =
          eventTestClient.getEvent(
              memberToken,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              eventId);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
      assertThat(response.getBody()).isNotNull();
      assertThat(response.getBody().getId()).isEqualTo(eventId);
      assertThat(response.getBody().getKind()).isEqualTo(EventKind.TIMEOUT);
      assertThat(response.getBody().getClockSeconds()).isEqualTo(2700);
    }

    @Test
    void shouldReturnNotFoundWhenUserNotInInstitution() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .createTeam("Test Team")
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createEvent("Test Team", "Opponent Team", EventKind.TIMEOUT, 2700, Side.OURS)
              .createUser("sub-outsider")
              .build();

      var outsideToken = tokenHelper.issueAccessToken("sub-outsider");
      Long eventId = scenario.events().getFirst().getId();

      ResponseEntity<EventDto> response =
          eventTestClient.getEvent(
              outsideToken,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              eventId);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnNotFoundWhenEventDoesNotExist() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-member")
              .createInstitution("Test Institution")
              .addMember("sub-member", InstitutionRole.MEMBER)
              .createTeam("Test Team")
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .build();

      var token = tokenHelper.issueAccessToken("sub-member");

      ResponseEntity<EventDto> response =
          eventTestClient.getEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              999L);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnNotFoundWhenInstitutionDoesNotExist() {
      factory.newScenario().createUser("sub-user").build();

      var token = tokenHelper.issueAccessToken("sub-user");

      ResponseEntity<EventDto> response = eventTestClient.getEvent(token, 999L, 1L, 1L, 1L);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnNotFoundWhenTeamDoesNotExist() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-member")
              .createInstitution("Test Institution")
              .addMember("sub-member", InstitutionRole.MEMBER)
              .build();

      var token = tokenHelper.issueAccessToken("sub-member");

      ResponseEntity<EventDto> response =
          eventTestClient.getEvent(token, scenario.institution().getId(), 999L, 1L, 1L);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnNotFoundWhenMatchDoesNotExist() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-member")
              .createInstitution("Test Institution")
              .addMember("sub-member", InstitutionRole.MEMBER)
              .createTeam("Test Team")
              .build();

      var token = tokenHelper.issueAccessToken("sub-member");

      ResponseEntity<EventDto> response =
          eventTestClient.getEvent(
              token, scenario.institution().getId(), scenario.teams().getFirst().getId(), 999L, 1L);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
  }

  @Nested
  class DeleteEvent {

    @Test
    void shouldDeleteEventWhenInstitutionAdminDeletesEvent() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .createTeam("Test Team")
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createEvent("Test Team", "Opponent Team", EventKind.TIMEOUT, 1800, Side.OURS)
              .build();

      var token = tokenHelper.issueAccessToken("sub-admin");
      Long eventId = scenario.events().getFirst().getId();

      ResponseEntity<Void> response =
          eventTestClient.deleteEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              eventId);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
      
      // Verify event is deleted from database
      assertThat(eventRepository.findById(eventId)).isEmpty();
      assertThat(eventRepository.findAll()).isEmpty();
    }

    @Test
    void shouldReturnForbiddenWhenInstitutionMemberTriesToDeleteEvent() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-member")
              .createInstitution("Test Institution")
              .addMember("sub-member", InstitutionRole.MEMBER)
              .createTeam("Test Team")
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createEvent("Test Team", "Opponent Team", EventKind.TIMEOUT, 1800, Side.OURS)
              .build();

      var token = tokenHelper.issueAccessToken("sub-member");
      Long eventId = scenario.events().getFirst().getId();

      ResponseEntity<Void> response =
          eventTestClient.deleteEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              eventId);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
      
      // Verify event still exists in database
      assertThat(eventRepository.findById(eventId)).isPresent();
      assertThat(eventRepository.findAll()).hasSize(1);
    }

    @Test
    void shouldReturnNotFoundWhenUserNotInInstitution() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .createTeam("Test Team")
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createEvent("Test Team", "Opponent Team", EventKind.TIMEOUT, 1800, Side.OURS)
              .createUser("sub-outsider")
              .build();

      var token = tokenHelper.issueAccessToken("sub-outsider");
      Long eventId = scenario.events().getFirst().getId();

      ResponseEntity<Void> response =
          eventTestClient.deleteEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              eventId);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
      
      // Verify event still exists in database
      assertThat(eventRepository.findById(eventId)).isPresent();
      assertThat(eventRepository.findAll()).hasSize(1);
    }

    @Test
    void shouldReturnNotFoundWhenInstitutionDoesNotExist() {
      factory.newScenario().createUser("sub-user").build();

      var token = tokenHelper.issueAccessToken("sub-user");

      ResponseEntity<Void> response = eventTestClient.deleteEvent(token, 999L, 1L, 1L, 1L);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnNotFoundWhenTeamDoesNotExist() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .build();

      var token = tokenHelper.issueAccessToken("sub-admin");

      ResponseEntity<Void> response =
          eventTestClient.deleteEvent(token, scenario.institution().getId(), 999L, 1L, 1L);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnNotFoundWhenMatchDoesNotExist() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .createTeam("Test Team")
              .build();

      var token = tokenHelper.issueAccessToken("sub-admin");

      ResponseEntity<Void> response =
          eventTestClient.deleteEvent(
              token, scenario.institution().getId(), scenario.teams().getFirst().getId(), 999L, 1L);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnNotFoundWhenEventDoesNotExist() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .createTeam("Test Team")
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .build();

      var token = tokenHelper.issueAccessToken("sub-admin");

      ResponseEntity<Void> response =
          eventTestClient.deleteEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              999L);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldDeleteComplexEventWithParticipants() {
      var scenario =
          factory
              .newScenario()
              .createUser("sub-admin")
              .createUser("sub-player1")
              .createUser("sub-player2")
              .createInstitution("Test Institution")
              .addMember("sub-admin", InstitutionRole.ADMIN)
              .addMember("sub-player1", InstitutionRole.MEMBER)
              .addMember("sub-player2", InstitutionRole.MEMBER)
              .createTeam("Test Team")
              .addTeamMember("Test Team", "sub-player1", 10, TeamRole.PLAYER)
              .addTeamMember("Test Team", "sub-player2", 11, TeamRole.PLAYER)
              .createMatch("Test Team", "Opponent Team", LocalDateTime.now(), "Test Location")
              .createAssignment("Test Team", "Opponent Team", "sub-player1")
              .createAssignment("Test Team", "Opponent Team", "sub-player2")
              .createEvent("Test Team", "Opponent Team", EventKind.SHOT, 2700, Side.OURS)
              .build();

      var token = tokenHelper.issueAccessToken("sub-admin");
      Long eventId = scenario.events().getFirst().getId();

      // Verify event exists before deletion
      assertThat(eventRepository.findById(eventId)).isPresent();
      assertThat(eventRepository.findAll()).hasSize(1);

      ResponseEntity<Void> response =
          eventTestClient.deleteEvent(
              token,
              scenario.institution().getId(),
              scenario.teams().getFirst().getId(),
              scenario.matches().getFirst().getId(),
              eventId);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
      
      // Verify event is deleted from database
      assertThat(eventRepository.findById(eventId)).isEmpty();
      assertThat(eventRepository.findAll()).isEmpty();
    }
  }
}
