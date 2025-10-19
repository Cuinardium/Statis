package ar.edu.itba.pf.statis.stat;

import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.institution.membership.InstitutionMember;
import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;
import ar.edu.itba.pf.statis.institution.membership.InstitutionMemberRepository;
import ar.edu.itba.pf.statis.institution.membership.InstitutionMemberId;
import ar.edu.itba.pf.statis.institution.InstitutionRepository;
import ar.edu.itba.pf.statis.match.Match;
import ar.edu.itba.pf.statis.match.MatchRepository;
import ar.edu.itba.pf.statis.match.assignment.Assignment;
import ar.edu.itba.pf.statis.match.assignment.AssignmentId;
import ar.edu.itba.pf.statis.match.assignment.AssignmentRepository;
import ar.edu.itba.pf.statis.match.event.Event;
import ar.edu.itba.pf.statis.match.event.EventParticipant;
import ar.edu.itba.pf.statis.match.event.EventRepository;
import ar.edu.itba.pf.statis.match.event.enums.*;
import ar.edu.itba.pf.statis.stat.dto.FoulCount;
import ar.edu.itba.pf.statis.stat.dto.GoalkeeperSavesPerShotResult;
import ar.edu.itba.pf.statis.stat.dto.GoalkeeperSavesPerShotZone;
import ar.edu.itba.pf.statis.stat.dto.ShotResultGoalPercentage;
import ar.edu.itba.pf.statis.stat.dto.ShotZoneGoalPercentage;
import ar.edu.itba.pf.statis.stat.dto.TeamStatsDto;
import ar.edu.itba.pf.statis.stat.dto.TurnoverCount;
import ar.edu.itba.pf.statis.team.Team;
import ar.edu.itba.pf.statis.team.TeamRepository;
import ar.edu.itba.pf.statis.team.membership.TeamMember;
import ar.edu.itba.pf.statis.team.membership.TeamMemberId;
import ar.edu.itba.pf.statis.team.membership.TeamMemberRepository;
import ar.edu.itba.pf.statis.team.membership.TeamRole;
import ar.edu.itba.pf.statis.user.User;
import ar.edu.itba.pf.statis.user.UserRepository;

import jakarta.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

@TestConfiguration
public class StatIntegrationTestScenario {

    @Autowired
    private InstitutionRepository institutionRepository;
    @Autowired
    private TeamRepository teamRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TeamMemberRepository teamMemberRepository;
    @Autowired
    private MatchRepository matchRepository;
    @Autowired
    private InstitutionMemberRepository institutionMemberRepository;
    @Autowired
    private EventRepository eventRepository;
    @Autowired
    private AssignmentRepository assignmentRepository;

    public static record ExpectedStats(
            int matchesPlayed,
            int shots,
            int goals,
            int saves,
            int goalsAllowed,
            List<ShotZoneGoalPercentage> shotZoneGoalPercentage,
            List<ShotResultGoalPercentage> shotResultGoalPercentage,
            List<GoalkeeperSavesPerShotZone> goalkeeperSavesPerShotZone,
            List<GoalkeeperSavesPerShotResult> goalkeeperSavesPerShotResult,
            List<FoulCount> foulCount,
            List<TurnoverCount> turnoverCount,
            Integer wins,
            Integer losses,
            Integer draws,
            Double turnoverPerMatch,
            Integer homeGoals,
            Integer awayGoals) {
    }

    public static Institution MAIN_INSTITUTION;
    public static Team MAIN_TEAM;
    public static List<Match> MAIN_MATCHES;
    public static List<User> MAIN_USERS;

    public static String OUTSIDER_SUB;
    public static String MEMBER_SUB;

    @PostConstruct
    public void populateHandballScenario() {

        // Oustider user
        Institution outsiderInstitution = new Institution("Outsider institution");
        institutionRepository.save(outsiderInstitution);

        // Stats counters for each user
        Map<String, Integer> shots = new HashMap<>();
        Map<String, Integer> goals = new HashMap<>();
        Map<String, Integer> saves = new HashMap<>();
        Map<String, Integer> goalsAllowed = new HashMap<>();
        // Initialize counters for all users
        for (int i = 1; i <= 10; i++) {
            String sub = "sub-" + i;
            shots.put(sub, 0);
            goals.put(sub, 0);
            saves.put(sub, 0);
            goalsAllowed.put(sub, 0);
        }
        // instituttion
        Institution institution = new Institution();
        institution.setName("Handball Academy");
        institution = institutionRepository.save(institution);
        MAIN_INSTITUTION = institution;

        User outsider = new User("outsider-sub", "oustsider", "outsider@outside.com", LocalDate.of(2000, 1, 1));
        outsider = userRepository.save(outsider);
        OUTSIDER_SUB = outsider.getSub();

        InstitutionMember membership = new InstitutionMember();
        InstitutionMemberId outsiderId = new InstitutionMemberId();
        outsiderId.setInstitutionId(outsiderInstitution.getId());
        outsiderId.setUserId(outsider.getId());
        membership.setId(outsiderId);
        membership.setInstitution(outsiderInstitution);
        membership.setUser(outsider);
        membership.setRole(InstitutionRole.MEMBER);
        institutionMemberRepository.save(membership);

        // Team
        Team team = new Team();
        team.setName("Handball Titans");
        team.setInstitution(institution);
        team = teamRepository.save(team);
        MAIN_TEAM = team;

        // Members
        List<User> users = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            String name = (i <= 2) ? "Goalkeeper " + i : "Player " + (i - 2);
            String email = name.toLowerCase().replace(" ", "") + "@team.com";
            LocalDate birthDate = LocalDate.of(2000, 1, i);
            User user = new User("sub-" + i, name, email, birthDate);
            user = userRepository.save(user);
            users.add(user);
        }
        MAIN_USERS = users;

        for (int i = 0; i < users.size(); i++) {
            User user = users.get(i);
            TeamMember member = new TeamMember();
            TeamMemberId id = new TeamMemberId();

            id.setTeamId(team.getId());
            id.setUserId(user.getId());
            member.setId(id);
            member.setTeam(team);
            member.setUser(user);
            member.setShirtNumber(10 + i);
            member.setTeamRole(i < 2 ? TeamRole.GOALKEEPER : TeamRole.PLAYER);

            teamMemberRepository.save(member);

            InstitutionMember instMember = new InstitutionMember();
            InstitutionMemberId instMemberId = new InstitutionMemberId();
            instMemberId.setInstitutionId(institution.getId());
            instMemberId.setUserId(user.getId());
            instMember.setId(instMemberId);
            instMember.setUser(user); 
            instMember.setInstitution(institution);
            instMember.setRole(InstitutionRole.MEMBER);
            institutionMemberRepository.save(instMember);
        }

        MEMBER_SUB = users.stream().map(User::getSub).findAny().get();

        // MAtches
        List<Match> matches = new ArrayList<>();

        for (int i = 1; i <= 5; i++) {
            Match match = new Match();
            match.setOpponent("Opponent " + i);
            match.setDatetime(LocalDateTime.now().minusDays(5 - i));
            match.setLocation("Stadium " + i);
            match.setTeam(team);
            match = matchRepository.save(match);
            matches.add(match);

            for (User user : users) {
                Assignment assignment = new Assignment();
                assignment.setUser(user);
                assignment.setMatch(match);
                AssignmentId id = new AssignmentId();
                id.setUserId(user.getId());
                id.setMatchId(match.getId());

                assignmentRepository.save(assignment);
                
            }
        }
        MAIN_MATCHES = matches;

        // Events
        for (Match match : matches) {

            // 10 SHOT events, alternating goal/miss, with variety
            for (int s = 0; s < 10; s++) {
                Event shot = new Event();
                shot.setMatch(match);
                shot.setKind(EventKind.SHOT);
                shot.setClockSeconds(60 * s);

                // Alternate zine and result
                if (s % 3 == 0) {
                    shot.setShotResult(ShotResult.TOP_LEFT);
                    shot.setShotZone(Zone.LEFT);
                } else if (s % 3 == 1) {
                    shot.setShotResult(ShotResult.CENTER);
                    shot.setShotZone(Zone.CENTER);
                } else {
                    shot.setShotResult(ShotResult.BOTTOM_RIGHT);
                    shot.setShotZone(Zone.RIGHT);
                }

                shot.setShotConverted(s % 2 == 0); // alternate goal/miss

                // Participants
                shot.setParticipants(new HashSet<>());

                // Shooter
                User shooter = users.get(2 + (s % 8));
                EventParticipant shooterPart = new EventParticipant();
                shooterPart.setEvent(shot);
                shooterPart.setRole(ParticipantRole.PRIMARY);
                shooterPart.setSide(Side.OURS);
                shooterPart.setUser(shooter);
                shot.getParticipants().add(shooterPart);
                // Track shots and goals
                String shooterSub = shooter.getSub();
                shots.put(shooterSub, shots.get(shooterSub) + 1);
                if (s % 2 == 0) {
                    goals.put(shooterSub, goals.get(shooterSub) + 1);
                }

                // Keeper
                EventParticipant keeperPart = new EventParticipant();
                keeperPart.setEvent(shot);
                keeperPart.setRole(ParticipantRole.SECONDARY);
                keeperPart.setSide(Side.OPPONENT);
                keeperPart.setOpponentShirtNumber(1 + (s % 2));
                shot.getParticipants().add(keeperPart);

                // Save
                eventRepository.save(shot);
            }

            // 10 ENEMY SHOT events, alternating our GKs and goal/save
            for (int e = 0; e < 10; e++) {
                Event enemyShot = new Event();
                enemyShot.setMatch(match);
                enemyShot.setKind(EventKind.SHOT);
                enemyShot.setClockSeconds(600 + 60 * e);

                // Alternate shot result and zone
                if (e % 3 == 0) {
                    enemyShot.setShotResult(ShotResult.TOP_LEFT);
                    enemyShot.setShotZone(Zone.LEFT);
                } else if (e % 3 == 1) {
                    enemyShot.setShotResult(ShotResult.CENTER);
                    enemyShot.setShotZone(Zone.CENTER);
                } else {
                    enemyShot.setShotResult(ShotResult.BOTTOM_RIGHT);
                    enemyShot.setShotZone(Zone.RIGHT);
                }

                enemyShot.setShotConverted(e % 2 == 1); // odd = goal, even = save
                enemyShot.setParticipants(new HashSet<>());

                // Enemy shooter
                EventParticipant enemyShooter = new EventParticipant();
                enemyShooter.setEvent(enemyShot);
                enemyShooter.setRole(ParticipantRole.PRIMARY);
                enemyShooter.setSide(Side.OPPONENT);
                enemyShooter.setOpponentShirtNumber(20 + e);
                enemyShot.getParticipants().add(enemyShooter);

                // Our GK
                User gk = users.get(e % 2);
                EventParticipant ourKeeper = new EventParticipant();
                ourKeeper.setEvent(enemyShot);
                ourKeeper.setRole(ParticipantRole.SECONDARY);
                ourKeeper.setSide(Side.OURS);
                ourKeeper.setUser(gk); // alternate GK 0 and 1
                enemyShot.getParticipants().add(ourKeeper);
                // Track saves and goals allowed
                String gkSub = gk.getSub();
                if (e % 2 == 0) {
                    saves.put(gkSub, saves.get(gkSub) + 1);
                } else {
                    goalsAllowed.put(gkSub, goalsAllowed.get(gkSub) + 1);
                }
                eventRepository.save(enemyShot);
            }

            // FOUL events (one technical, one walking)
            Event foul1 = new Event();

            foul1.setMatch(match);
            foul1.setKind(EventKind.FOUL);
            foul1.setClockSeconds(700);
            foul1.setFoulType(FoulType.FOUL);
            foul1.setParticipants(new HashSet<>());

            // Offender
            User offender1 = users.get(3);
            EventParticipant offenderPart1 = new EventParticipant();
            offenderPart1.setEvent(foul1);
            offenderPart1.setRole(ParticipantRole.PRIMARY);
            offenderPart1.setSide(Side.OURS);
            offenderPart1.setUser(offender1);
            foul1.getParticipants().add(offenderPart1);

            // victim
            EventParticipant victimPart1 = new EventParticipant();
            victimPart1.setEvent(foul1);
            victimPart1.setRole(ParticipantRole.SECONDARY);
            victimPart1.setSide(Side.OPPONENT);
            victimPart1.setOpponentShirtNumber(5);
            foul1.getParticipants().add(victimPart1);
            eventRepository.save(foul1);

            // Foul 2
            Event foul2 = new Event();

            foul2.setMatch(match);
            foul2.setKind(EventKind.FOUL);
            foul2.setClockSeconds(1200);
            foul2.setFoulType(FoulType.WALKING);
            foul2.setParticipants(new HashSet<>());

            User walker = users.get(4);
            EventParticipant walkerPart = new EventParticipant();
            walkerPart.setEvent(foul2);
            walkerPart.setRole(ParticipantRole.PRIMARY);
            walkerPart.setSide(Side.OURS);
            walkerPart.setUser(walker);
            foul2.getParticipants().add(walkerPart);
            eventRepository.save(foul2);

            // TURNOVER events
            Event turnover1 = new Event();

            turnover1.setMatch(match);
            turnover1.setKind(EventKind.TURNOVER);
            turnover1.setClockSeconds(1500);
            turnover1.setTurnoverReason(TurnoverReason.BAD_PASS);
            turnover1.setParticipants(new HashSet<>());

            User turner1 = users.get(5);
            EventParticipant turnerPart1 = new EventParticipant();
            turnerPart1.setEvent(turnover1);
            turnerPart1.setRole(ParticipantRole.PRIMARY);
            turnerPart1.setSide(Side.OURS);
            turnerPart1.setUser(turner1);
            turnover1.getParticipants().add(turnerPart1);

            eventRepository.save(turnover1);

            Event turnover2 = new Event();
            turnover2.setMatch(match);
            turnover2.setKind(EventKind.TURNOVER);
            turnover2.setClockSeconds(1800);
            turnover2.setTurnoverReason(TurnoverReason.BAD_CONTROL);
            turnover2.setParticipants(new HashSet<>());

            User turner2 = users.get(6);
            EventParticipant turnerPart2 = new EventParticipant();
            turnerPart2.setEvent(turnover2);
            turnerPart2.setRole(ParticipantRole.PRIMARY);
            turnerPart2.setSide(Side.OURS);
            turnerPart2.setUser(turner2);
            turnover2.getParticipants().add(turnerPart2);

            eventRepository.save(turnover2);

            // SANCTION event (penalty)
            Event sanction = new Event();

            sanction.setMatch(match);
            sanction.setKind(EventKind.SANCTION);
            sanction.setClockSeconds(2000);
            sanction.setSanction(Sanction.TWO_MIN);
            sanction.setParticipants(new HashSet<>());

            User sanctioned = users.get(7);
            EventParticipant sanctionedPart = new EventParticipant();
            sanctionedPart.setEvent(sanction);
            sanctionedPart.setRole(ParticipantRole.PRIMARY);
            sanctionedPart.setSide(Side.OURS);
            sanctionedPart.setUser(sanctioned);
            sanction.getParticipants().add(sanctionedPart);

            eventRepository.save(sanction);
        }
    }

    /**
     * Returns the expected TeamStatsDto for the main team, based on the deterministic scenario above.
     * If you change the scenario, update these values accordingly.
     */
    public static TeamStatsDto getExpectedMainTeamStatsDto() {
        // --- Basic stats ---
        int matchesPlayed = 5;
        int wins = 0;
        int losses = 0;
        int draws = 5;

        // --- Shot stats ---
        // 5 matches × 10 shots = 50 shots
        // 3 zones: LEFT, CENTER, RIGHT
        // Each zone: 20, 15, 15 shots
        // Each zone: 10, 5, 10 shots
        List<ShotZoneGoalPercentage> shotZoneGoalPercentage = List.of(
                new ShotZoneGoalPercentage(Zone.LEFT, (10 / 20.0) * 100),
                new ShotZoneGoalPercentage(Zone.CENTER, (5 / 15.0) * 100),
                new ShotZoneGoalPercentage(Zone.RIGHT, (10 / 15.0) * 100)
        );
        // 3 results: TOP_LEFT, CENTER, BOTTOM_RIGHT (round robin)
        List<ShotResultGoalPercentage> shotResultGoalPercentage = List.of(
                new ShotResultGoalPercentage(ShotResult.TOP_LEFT, 52.94),
                new ShotResultGoalPercentage(ShotResult.CENTER, 47.06),
                new ShotResultGoalPercentage(ShotResult.BOTTOM_RIGHT, 50.0)
        );

        // --- Goalkeeper stats ---
        // 5 matches × 10 enemy shots = 50, every even-indexed shot is a save
        // 3 zones: LEFT, CENTER, RIGHT (round robin)
        List<GoalkeeperSavesPerShotZone> goalkeeperSavesPerShotZone = List.of(
                new GoalkeeperSavesPerShotZone(Zone.LEFT, 52.94),
                new GoalkeeperSavesPerShotZone(Zone.CENTER, 47.06),
                new GoalkeeperSavesPerShotZone(Zone.RIGHT, 50.0)
        );
        // 3 results: TOP_LEFT, CENTER, BOTTOM_RIGHT (round robin)
        List<GoalkeeperSavesPerShotResult> goalkeeperSavesPerShotResult = List.of(
                new GoalkeeperSavesPerShotResult(ShotResult.TOP_LEFT, 52.94),
                new GoalkeeperSavesPerShotResult(ShotResult.CENTER, 47.06),
                new GoalkeeperSavesPerShotResult(ShotResult.BOTTOM_RIGHT, 50.0)
        );

        // --- Foul stats ---
        // 5 matches × 2 fouls = 10 fouls (5 FOUL, 5 WALKING)
        List<FoulCount> foulCount = List.of(
                new FoulCount(FoulType.FOUL, 5L),
                new FoulCount(FoulType.WALKING, 5L)
        );
        // --- Turnover stats ---
        // 5 matches × 2 turnovers = 10
        double turnoverPerMatch = 2.0;

        // Build and return the DTO
        TeamStatsDto dto = new TeamStatsDto();
        dto.setWins(wins);
        dto.setLosses(losses);
        dto.setDraws(draws);
        dto.setMatchesPlayed(matchesPlayed);
        dto.setShotZoneGoalPercentage(shotZoneGoalPercentage);
        dto.setShotResultGoalPercentage(shotResultGoalPercentage);
        dto.setGoalkeeperSavesPerShotZone(goalkeeperSavesPerShotZone);
        dto.setGoalkeeperSavesPerShotResult(goalkeeperSavesPerShotResult);
        dto.setFoulCount(foulCount);
        dto.setTurnoverPerMatch(turnoverPerMatch);
        return dto;
    }
}

