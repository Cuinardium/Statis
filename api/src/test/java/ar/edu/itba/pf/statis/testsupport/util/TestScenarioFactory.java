package ar.edu.itba.pf.statis.testsupport.util;

import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.institution.InstitutionRepository;
import ar.edu.itba.pf.statis.institution.membership.InstitutionMember;
import ar.edu.itba.pf.statis.institution.membership.InstitutionMemberRepository;
import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;
import ar.edu.itba.pf.statis.invitation.Invitation;
import ar.edu.itba.pf.statis.invitation.InvitationRepository;
import ar.edu.itba.pf.statis.invitation.InvitationStatus;
import ar.edu.itba.pf.statis.match.Match;
import ar.edu.itba.pf.statis.match.MatchRepository;
import ar.edu.itba.pf.statis.match.assignment.Assignment;
import ar.edu.itba.pf.statis.match.assignment.AssignmentRepository;
import ar.edu.itba.pf.statis.match.event.Event;
import ar.edu.itba.pf.statis.match.event.EventParticipant;
import ar.edu.itba.pf.statis.match.event.EventRepository;
import ar.edu.itba.pf.statis.match.event.enums.EventKind;
import ar.edu.itba.pf.statis.match.event.enums.ParticipantRole;
import ar.edu.itba.pf.statis.match.event.enums.Side;
import ar.edu.itba.pf.statis.team.Team;
import ar.edu.itba.pf.statis.team.TeamRepository;
import ar.edu.itba.pf.statis.team.membership.TeamMember;
import ar.edu.itba.pf.statis.team.membership.TeamMemberRepository;
import ar.edu.itba.pf.statis.team.membership.TeamRole;
import ar.edu.itba.pf.statis.training.Training;
import ar.edu.itba.pf.statis.training.TrainingRepository;
import ar.edu.itba.pf.statis.training.TrainingTemplate;
import ar.edu.itba.pf.statis.training.TrainingTemplateRepository;
import ar.edu.itba.pf.statis.training.absence.TrainingAbsence;
import ar.edu.itba.pf.statis.training.absence.TrainingAbsenceRepository;
import ar.edu.itba.pf.statis.user.User;
import ar.edu.itba.pf.statis.user.UserRepository;
import jakarta.transaction.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Component
public class TestScenarioFactory {

    private final UserRepository userRepo;
    private final InstitutionRepository institutionRepo;
    private final InstitutionMemberRepository memberRepo;
    private final InvitationRepository invitationRepo;
    private final TeamRepository teamRepo;
    private final TeamMemberRepository teamMemberRepo;
    private final MatchRepository matchRepo;
    private final AssignmentRepository assignmentRepo;
    private final EventRepository eventRepo;
    private final TrainingTemplateRepository trainingTemplateRepo;
    private final TrainingRepository trainingRepo;
    private final TrainingAbsenceRepository trainingAbsenceRepo;

    public TestScenarioFactory(
            UserRepository userRepo,
            InstitutionRepository institutionRepo,
            InstitutionMemberRepository memberRepo,
            InvitationRepository invitationRepo,
            TeamRepository teamRepo,
            TeamMemberRepository teamMemberRepo,
            MatchRepository matchRepo,
            AssignmentRepository assignmentRepo,
            EventRepository eventRepo,
            TrainingTemplateRepository trainingTemplateRepo,
            TrainingRepository trainingRepo,
            TrainingAbsenceRepository trainingAbsenceRepo) {
        this.userRepo = userRepo;
        this.institutionRepo = institutionRepo;
        this.memberRepo = memberRepo;
        this.invitationRepo = invitationRepo;
        this.teamRepo = teamRepo;
        this.teamMemberRepo = teamMemberRepo;
        this.matchRepo = matchRepo;
        this.assignmentRepo = assignmentRepo;
        this.eventRepo = eventRepo;
        this.trainingTemplateRepo = trainingTemplateRepo;
        this.trainingRepo = trainingRepo;
        this.trainingAbsenceRepo = trainingAbsenceRepo;
    }

    public ScenarioBuilder newScenario() {
        return new ScenarioBuilder();
    }

    @Transactional
    public void reset() {
        // Aca importa el orden por las FK
        trainingAbsenceRepo.deleteAll();
        trainingRepo.deleteAll();
        trainingTemplateRepo.deleteAll();
        eventRepo.deleteAll();
        assignmentRepo.deleteAll();
        matchRepo.deleteAll();
        teamMemberRepo.deleteAll();
        teamRepo.deleteAll();
        invitationRepo.deleteAll();
        memberRepo.deleteAll();
        institutionRepo.deleteAll();
        userRepo.deleteAll();
    }

    public class ScenarioBuilder {

        private final List<User> users = new ArrayList<>();
        private Institution institution;
        private final List<InstitutionMember> members = new ArrayList<>();
        private final List<Invitation> invitations = new ArrayList<>();
        private final List<Team> teams = new ArrayList<>();
        private final List<TeamMember> teamMembers = new ArrayList<>();
        private final List<Match> matches = new ArrayList<>();
        private final List<Assignment> assignments = new ArrayList<>();
        private final List<Event> events = new ArrayList<>();
        private final List<TrainingTemplate> trainingTemplates = new ArrayList<>();
        private final List<Training> trainings = new ArrayList<>();
        private final List<TrainingAbsence> trainingAbsences = new ArrayList<>();

        private final Map<String, User> subMap = new HashMap<>();

        @Transactional
        public ScenarioBuilder createUser(String sub) {
            User user = new User(sub, "User " + sub, sub + "@mail.com", LocalDate.of(1990, 1, 1));
            user = userRepo.save(user);
            users.add(user);
            subMap.put(sub, user);
            return this;
        }

        @Transactional
        public ScenarioBuilder createUser(String sub, String email) {
            User user = new User(sub, "User " + sub, email, LocalDate.of(1990, 1, 1));
            user = userRepo.save(user);
            users.add(user);
            subMap.put(sub, user);
            return this;
        }

        @Transactional
        public ScenarioBuilder createInstitution(String name) {
            this.institution = institutionRepo.save(new Institution(name));
            return this;
        }

        @Transactional
        public ScenarioBuilder addMember(String sub, InstitutionRole role) {
            User user = getUser(sub);
            InstitutionMember member = new InstitutionMember();
            member.setUser(user);
            member.setInstitution(institution);
            member.setRole(role);
            members.add(memberRepo.save(member));
            return this;
        }

        @Transactional
        public ScenarioBuilder inviteUser(String sub, InvitationStatus status) {
            User user = getUser(sub);
            Invitation invitation = new Invitation(user, institution, status);
            invitations.add(invitationRepo.save(invitation));
            return this;
        }

        @Transactional
        public ScenarioBuilder createTeam(String name) {
            Team team = new Team(name, institution);
            teams.add(teamRepo.save(team));
            return this;
        }

        @Transactional
        public ScenarioBuilder addTeamMember(
                String teamName, String sub, int shirtNumber, TeamRole role) {
            Team team = teams.stream()
                    .filter(t -> t.getName().equals(teamName))
                    .findFirst()
                    .orElseThrow();
            User user = getUser(sub);
            TeamMember member = new TeamMember();
            member.setTeam(team);
            member.setUser(user);
            member.setShirtNumber(shirtNumber);
            member.setTeamRole(role);
            teamMembers.add(teamMemberRepo.save(member));
            return this;
        }

        @Transactional
        public ScenarioBuilder createMatch(String teamName, String opponent, LocalDateTime datetime, String location) {
            Team team = teams.stream()
                    .filter(t -> t.getName().equals(teamName))
                    .findFirst()
                    .orElseThrow();
            Match match = new Match(opponent, datetime, location, team);
            matches.add(matchRepo.save(match));
            return this;
        }

        @Transactional
        public ScenarioBuilder createAssignment(String teamName, String matchOpponent, String playerSub) {
            Team team = teams.stream()
                    .filter(t -> t.getName().equals(teamName))
                    .findFirst()
                    .orElseThrow();
            Match match = matches.stream()
                    .filter(m -> m.getOpponent().equals(matchOpponent) && m.getTeam().equals(team))
                    .findFirst()
                    .orElseThrow();
            User player = getUser(playerSub);
            Assignment assignment = new Assignment();
            assignment.setMatch(match);
            assignment.setUser(player);
            assignments.add(assignmentRepo.save(assignment));
            return this;
        }

        @Transactional
        public ScenarioBuilder createEvent(String teamName, String matchOpponent, EventKind kind, Integer clockSeconds, Side side) {
            Team team = teams.stream()
                    .filter(t -> t.getName().equals(teamName))
                    .findFirst()
                    .orElseThrow();
            Match match = matches.stream()
                    .filter(m -> m.getOpponent().equals(matchOpponent) && m.getTeam().equals(team))
                    .findFirst()
                    .orElseThrow();
            Event event = new Event();
            event.setMatch(match);
            event.setKind(kind);
            event.setClockSeconds(clockSeconds);
            event.setSide(side);
            events.add(eventRepo.save(event));
            return this;
        }

        public ScenarioBuilder createEvent(String teamName, String matchOpponent, EventKind kind, Integer clockSeconds, Side side, String participantSub) {
            Team team = teams.stream()
                    .filter(t -> t.getName().equals(teamName))
                    .findFirst()
                    .orElseThrow();
            Match match = matches.stream()
                    .filter(m -> m.getOpponent().equals(matchOpponent) && m.getTeam().equals(team))
                    .findFirst()
                    .orElseThrow();
            User participant = users.stream().filter(u -> u.getSub().equals(participantSub)).findFirst().orElseThrow();

            Set<EventParticipant> participants = Set.of(new EventParticipant(ParticipantRole.PRIMARY, participant));

            Event event = new Event();
            participants.forEach(p -> p.setEvent(event));
            event.setMatch(match);
            event.setKind(kind);
            event.setClockSeconds(clockSeconds);
            event.setSide(side);
            event.setParticipants(participants);
            events.add(eventRepo.save(event));
            return this;
        }

        @Transactional
        public ScenarioBuilder createTrainingTemplate(DayOfWeek day, LocalTime time, String... teamNames) {
            TrainingTemplate template = new TrainingTemplate();
            template.setDay(day);
            template.setTime(time);
            template.setInstitution(institution);
            
            // Save template first without teams
            TrainingTemplate savedTemplate = trainingTemplateRepo.save(template);
            
            // Then add teams one by one and save each time
            for (String teamName : teamNames) {
                Team team = teams.stream()
                        .filter(t -> t.getName().equals(teamName))
                        .findFirst()
                        .orElseThrow(() -> new IllegalArgumentException("Team not found: " + teamName));
                
                // Add team to template's collection (inverse side)
                savedTemplate.getTeams().add(team);
                team.getTrainingTemplates().add(savedTemplate);
                teamRepo.save(team);
                
                // Save template again to persist the relationship
                savedTemplate = trainingTemplateRepo.save(savedTemplate);
            }
            
            trainingTemplates.add(savedTemplate);
            return this;
        }

        @Transactional
        public ScenarioBuilder createTraining(String templateDay, LocalTime templateTime, LocalDate date) {
            TrainingTemplate template = trainingTemplates.stream()
                    .filter(t -> t.getDay().equals(DayOfWeek.valueOf(templateDay.toUpperCase())) && 
                                 t.getTime().equals(templateTime))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Training template not found"));
            
            Training training = new Training();
            training.setDate(date);
            training.setTrainingTemplate(template);
            template.addTraining(training);
            
            trainings.add(trainingRepo.save(training));
            return this;
        }

        @Transactional
        public ScenarioBuilder createTrainingAbsence(String trainingDate, String userSub, String reason) {
            Training training = trainings.stream()
                    .filter(t -> t.getDate().equals(LocalDate.parse(trainingDate)))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Training not found for date: " + trainingDate));
            
            User user = getUser(userSub);
            TrainingAbsence absence = new TrainingAbsence();
            absence.setTraining(training);
            absence.setUser(user);
            absence.setReason(reason);
            training.addAbsence(absence);
            
            trainingAbsences.add(trainingAbsenceRepo.save(absence));
            return this;
        }

        private User getUser(String sub) {
            User user = subMap.get(sub);
            if (user == null) {
                user = userRepo.findBySub(sub).orElseThrow(
                            () -> new IllegalArgumentException("User not found for sub: " + sub));

            }

            return user;
        }

        public TestScenario build() {
            return new TestScenario(
                    users, institution, members, invitations, teams, teamMembers, matches, assignments, events, 
                    trainingTemplates, trainings, trainingAbsences, subMap);
        }
    }

    public record TestScenario(
            List<User> users,
            Institution institution,
            List<InstitutionMember> institutionMembers,
            List<Invitation> invitations,
            List<Team> teams,
            List<TeamMember> teamMembers,
            List<Match> matches,
            List<Assignment> assignments,
            List<Event> events,
            List<TrainingTemplate> trainingTemplates,
            List<Training> trainings,
            List<TrainingAbsence> trainingAbsences,
            Map<String, User> usersBySub) {
        public User getUser(String sub) {
            return usersBySub.get(sub);
        }
    }
}
