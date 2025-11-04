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
import ar.edu.itba.pf.statis.stat.dto.MatchAssignmentStatsDto;
import ar.edu.itba.pf.statis.stat.dto.MatchStatsDto;
import ar.edu.itba.pf.statis.stat.dto.ShotResultStats;
import ar.edu.itba.pf.statis.stat.dto.ShotZoneStats;
import ar.edu.itba.pf.statis.stat.dto.TeamStatsDto;
import ar.edu.itba.pf.statis.stat.dto.TurnoverCount;
import ar.edu.itba.pf.statis.stat.dto.TeamMemberStatsDto;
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

    public static Institution MAIN_INSTITUTION;
    public static Team MAIN_TEAM;
    public static List<Match> MAIN_MATCHES;
    public static List<User> MAIN_USERS;

    public static Institution EMPTY_INSTITUTION;
    public static Team EMPTY_TEAM;
    public static Match EMPTY_MATCH;
    public static User EMPTY_MEMBER;
    public static User EMPTY_PLAYER;

    public static String OUTSIDER_SUB;
    public static String MEMBER_SUB;
    public static String EMPTY_MEMBER_SUB;

    private static final Map<Long, TeamMemberStatsDto> expectedMemberStats = new HashMap<>();
    private static TeamStatsDto expectedTeamStats;
    private static final Map<Long, MatchStatsDto> expectedMatchStats = new HashMap<>();
    private static final Map<String, MatchAssignmentStatsDto> expectedMatchAssignmentStats = new HashMap<>();

    // Empty scenario expected DTOs
    private static TeamStatsDto expectedEmptyTeamStats;
    private static TeamMemberStatsDto expectedEmptyTeamMemberStats;
    private static MatchStatsDto expectedEmptyMatchStats;
    private static MatchAssignmentStatsDto expectedEmptyMatchAssignmentStats;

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

        // Initialize expected DTOs for each user
        for (User user : users) {
            TeamMemberStatsDto dto = new TeamMemberStatsDto();
            dto.setGoals(0);
            dto.setMatchesPlayed(0);
            dto.setShotZoneStats(new ArrayList<>());
            dto.setShotResultStats(new ArrayList<>());
            dto.setGoalkeeperSavesPerShotZone(new ArrayList<>());
            dto.setGoalkeeperSavesPerShotResult(new ArrayList<>());
            dto.setFoulCount(new ArrayList<>());
            expectedMemberStats.put(user.getId(), dto);
        }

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
                assignment.setId(id);

                assignmentRepository.save(assignment);

            }
        }
        MAIN_MATCHES = matches;

        // Set matches played for all users
        for (TeamMemberStatsDto dto : expectedMemberStats.values()) {
            dto.setMatchesPlayed(5);
        }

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
                    shot.setShotZone(Zone.INTERIOR_LEFT);
                } else if (s % 3 == 1) {
                    shot.setShotResult(ShotResult.CENTER);
                    shot.setShotZone(Zone.INTERIOR_CENTER);
                } else {
                    shot.setShotResult(ShotResult.BOTTOM_RIGHT);
                    shot.setShotZone(Zone.INTERIOR_RIGHT);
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

                // Update expected DTO for shooter
                TeamMemberStatsDto dto = expectedMemberStats.get(shooter.getId());
                dto.setGoals(dto.getGoals() + (shot.getShotConverted() ? 1 : 0));

                // Update shotZoneStats
                boolean foundZone = false;
                for (ShotZoneStats sz : dto.getShotZoneStats()) {
                    if (sz.getShotZone().equals(shot.getShotZone())) {
                        sz.setGoals(sz.getGoals() + (shot.getShotConverted() ? 1 : 0));
                        sz.setMisses(sz.getMisses() + (shot.getShotConverted() ? 0 : 1));
                        foundZone = true;
                        break;
                    }
                }
                if (!foundZone) {
                    dto.getShotZoneStats().add(new ShotZoneStats(shot.getShotZone(), shot.getShotConverted() ? 1L : 0L,
                            shot.getShotConverted() ? 0L : 1L));
                }

                // Update shotResultStats
                boolean foundResult = false;
                for (ShotResultStats sr : dto.getShotResultStats()) {
                    if (sr.getShotResult().equals(shot.getShotResult())) {
                        sr.setGoals(sr.getGoals() + (shot.getShotConverted() ? 1 : 0));
                        sr.setMisses(sr.getMisses() + (shot.getShotConverted() ? 0 : 1));
                        foundResult = true;
                        break;
                    }
                }
                if (!foundResult) {
                    dto.getShotResultStats().add(new ShotResultStats(shot.getShotResult(),
                            shot.getShotConverted() ? 1L : 0L, shot.getShotConverted() ? 0L : 1L));
                }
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
                    enemyShot.setShotZone(Zone.INTERIOR_LEFT);
                } else if (e % 3 == 1) {
                    enemyShot.setShotResult(ShotResult.CENTER);
                    enemyShot.setShotZone(Zone.INTERIOR_CENTER);
                } else {
                    enemyShot.setShotResult(ShotResult.BOTTOM_RIGHT);
                    enemyShot.setShotZone(Zone.INTERIOR_RIGHT);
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

                // Update expected DTO for goalkeeper
                TeamMemberStatsDto dto = expectedMemberStats.get(gk.getId());

                // Update goalkeeperSavesPerShotZone
                boolean foundZoneGk = false;
                for (GoalkeeperSavesPerShotZone gz : dto.getGoalkeeperSavesPerShotZone()) {
                    if (gz.getShotZone().equals(enemyShot.getShotZone())) {
                        gz.setSaves(gz.getSaves() + (enemyShot.getShotConverted() ? 0 : 1));
                        gz.setGoalsAllowed(gz.getGoalsAllowed() + (enemyShot.getShotConverted() ? 1 : 0));
                        foundZoneGk = true;
                        break;
                    }
                }
                if (!foundZoneGk) {
                    dto.getGoalkeeperSavesPerShotZone().add(new GoalkeeperSavesPerShotZone(enemyShot.getShotZone(),
                            enemyShot.getShotConverted() ? 0L : 1L, enemyShot.getShotConverted() ? 1L : 0L));
                }

                // Update goalkeeperSavesPerShotResult
                boolean foundResultGk = false;
                for (GoalkeeperSavesPerShotResult gr : dto.getGoalkeeperSavesPerShotResult()) {
                    if (gr.getShotResult().equals(enemyShot.getShotResult())) {
                        gr.setSaves(gr.getSaves() + (enemyShot.getShotConverted() ? 0 : 1));
                        gr.setGoalsAllowed(gr.getGoalsAllowed() + (enemyShot.getShotConverted() ? 1 : 0));
                        foundResultGk = true;
                        break;
                    }
                }
                if (!foundResultGk) {
                    dto.getGoalkeeperSavesPerShotResult()
                            .add(new GoalkeeperSavesPerShotResult(enemyShot.getShotResult(),
                                    enemyShot.getShotConverted() ? 0L : 1L, enemyShot.getShotConverted() ? 1L : 0L));
                }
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

            // Update expected DTO for offender
            TeamMemberStatsDto dto = expectedMemberStats.get(offender1.getId());
            boolean foundFoul = false;
            for (FoulCount fc : dto.getFoulCount()) {
                if (fc.getFoulType().equals(foul1.getFoulType())) {
                    fc.setCount(fc.getCount() + 1);
                    foundFoul = true;
                    break;
                }
            }
            if (!foundFoul) {
                dto.getFoulCount().add(new FoulCount(foul1.getFoulType(), 1L));
            }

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

            // Update expected DTO for walker
            TeamMemberStatsDto dto2 = expectedMemberStats.get(walker.getId());
            boolean foundFoul2 = false;
            for (FoulCount fc : dto2.getFoulCount()) {
                if (fc.getFoulType().equals(foul2.getFoulType())) {
                    fc.setCount(fc.getCount() + 1);
                    foundFoul2 = true;
                    break;
                }
            }
            if (!foundFoul2) {
                dto2.getFoulCount().add(new FoulCount(foul2.getFoulType(), 1L));
            }

            // Foul 3 (opponent)
            Event foul3 = new Event();
            foul3.setMatch(match);
            foul3.setKind(EventKind.FOUL);
            foul3.setClockSeconds(1300);
            foul3.setFoulType(FoulType.WALKING);
            foul3.setParticipants(new HashSet<>());

            // Offender (opponent)
            EventParticipant offenderPart3 = new EventParticipant();
            offenderPart3.setEvent(foul3);
            offenderPart3.setRole(ParticipantRole.PRIMARY);
            offenderPart3.setSide(Side.OPPONENT);
            offenderPart3.setOpponentShirtNumber(10);
            foul3.getParticipants().add(offenderPart3);

            eventRepository.save(foul3);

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

            // Turnover 3 (opponent)
            Event turnover3 = new Event();
            turnover3.setMatch(match);
            turnover3.setKind(EventKind.TURNOVER);
            turnover3.setClockSeconds(1900);
            turnover3.setTurnoverReason(TurnoverReason.BAD_PASS);
            turnover3.setParticipants(new HashSet<>());
            // Turner (opponent)
            EventParticipant turnerPart3 = new EventParticipant();
            turnerPart3.setEvent(turnover3);
            turnerPart3.setRole(ParticipantRole.PRIMARY);
            turnerPart3.setSide(Side.OPPONENT);
            turnerPart3.setOpponentShirtNumber(15);
            turnover3.getParticipants().add(turnerPart3);
            eventRepository.save(turnover3);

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

        // Calculate expected match stats for each match
        for (Match match : matches) {
            MatchStatsDto matchStats = new MatchStatsDto();

            // Calculate match score (5 our goals, 5 opponent goals per match)
            matchStats.setHomeGoals(5);
            matchStats.setAwayGoals(5);

            // Calculate shot zone stats (same pattern for each match)
            List<ShotZoneStats> shotZoneStats = new ArrayList<>();
            shotZoneStats.add(new ShotZoneStats(Zone.INTERIOR_LEFT, 2L, 2L)); // 4 shots, 2 goals, 2 misses
            shotZoneStats.add(new ShotZoneStats(Zone.INTERIOR_CENTER, 1L, 2L)); // 3 shots, 1 goals, 2 miss
            shotZoneStats.add(new ShotZoneStats(Zone.INTERIOR_RIGHT, 2L, 1L)); // 3 shots, 2 goals, 1 miss
            matchStats.setShotZoneStats(shotZoneStats);

            // Calculate shot result stats (same pattern for each match)
            List<ShotResultStats> shotResultStats = new ArrayList<>();
            shotResultStats.add(new ShotResultStats(ShotResult.TOP_LEFT, 2L, 2L));
            shotResultStats.add(new ShotResultStats(ShotResult.CENTER, 1L, 2L));
            shotResultStats.add(new ShotResultStats(ShotResult.BOTTOM_RIGHT, 2L, 1L));
            matchStats.setShotResultStats(shotResultStats);

            // Calculate goalkeeper saves per shot zone
            List<GoalkeeperSavesPerShotZone> gkZoneStats = new ArrayList<>();
            gkZoneStats.add(new GoalkeeperSavesPerShotZone(Zone.INTERIOR_LEFT, 2L, 2L)); // 2 saves, 2 goals allowed
            gkZoneStats.add(new GoalkeeperSavesPerShotZone(Zone.INTERIOR_CENTER, 1L, 2L)); // 1 save, 2 goals allowed
            gkZoneStats.add(new GoalkeeperSavesPerShotZone(Zone.INTERIOR_RIGHT, 2L, 1L)); // 2 save, 1 goals allowed
            matchStats.setGoalkeeperSavesPerShotZone(gkZoneStats);

            // Calculate goalkeeper saves per shot result
            List<GoalkeeperSavesPerShotResult> gkResultStats = new ArrayList<>();
            gkResultStats.add(new GoalkeeperSavesPerShotResult(ShotResult.TOP_LEFT, 2L, 2L));
            gkResultStats.add(new GoalkeeperSavesPerShotResult(ShotResult.CENTER, 1L, 2L));
            gkResultStats.add(new GoalkeeperSavesPerShotResult(ShotResult.BOTTOM_RIGHT, 2L, 1L));
            matchStats.setGoalkeeperSavesPerShotResult(gkResultStats);

            // Calculate foul count (same for each match)
            List<FoulCount> foulCount = new ArrayList<>();
            foulCount.add(new FoulCount(FoulType.FOUL, 1L));
            foulCount.add(new FoulCount(FoulType.WALKING, 1L));
            matchStats.setFoulCount(foulCount);

            // Calculate turnover count (same for each match)
            List<TurnoverCount> turnoverCount = new ArrayList<>();
            turnoverCount.add(new TurnoverCount(TurnoverReason.BAD_PASS, 1L));
            turnoverCount.add(new TurnoverCount(TurnoverReason.BAD_CONTROL, 1L));
            matchStats.setTurnovers(turnoverCount);

            expectedMatchStats.put(match.getId(), matchStats);
        }

        // Calculate expected match assignment stats for each match-user combination
        for (Match match : matches) {
            for (User user : users) {
                String key = match.getId() + "-" + user.getId();
                MatchAssignmentStatsDto assignmentStats = new MatchAssignmentStatsDto();

                // Calculate goals for this user in this match
                int userGoals = 0;
                List<ShotZoneStats> userShotZoneStats = new ArrayList<>();
                List<ShotResultStats> userShotResultStats = new ArrayList<>();
                List<GoalkeeperSavesPerShotZone> userGkZoneStats = new ArrayList<>();
                List<GoalkeeperSavesPerShotResult> userGkResultStats = new ArrayList<>();
                List<FoulCount> userFoulCount = new ArrayList<>();
                List<TurnoverCount> userTurnoverCount = new ArrayList<>();

                // Calculate based on user's role in the event generation pattern
                int userIndex = users.indexOf(user);

                if (userIndex >= 2) { // Player (not goalkeeper)
                    // This user participates as shooter in some shots
                    for (int s = 0; s < 10; s++) {
                        if (users.get(2 + (s % 8)).equals(user)) {
                            userGoals += (s % 2 == 0) ? 1 : 0; // Every even shot is a goal

                            // Update shot zone and result stats based on shot pattern
                            Zone zone = (s % 3 == 0) ? Zone.INTERIOR_LEFT : (s % 3 == 1) ? Zone.INTERIOR_CENTER : Zone.INTERIOR_RIGHT;
                            ShotResult result = (s % 3 == 0) ? ShotResult.TOP_LEFT
                                    : (s % 3 == 1) ? ShotResult.CENTER : ShotResult.BOTTOM_RIGHT;
                            boolean isGoal = (s % 2 == 0);

                            // Update shot zone stats
                            updateShotZoneStats(userShotZoneStats, zone, isGoal);
                            // Update shot result stats
                            updateShotResultStats(userShotResultStats, result, isGoal);
                        }
                    }
                }

                if (userIndex < 2) { // Goalkeeper
                    // This user participates as goalkeeper in some enemy shots
                    for (int e = 0; e < 10; e++) {
                        if (users.get(e % 2).equals(user)) {
                            Zone zone = (e % 3 == 0) ? Zone.INTERIOR_LEFT : (e % 3 == 1) ? Zone.INTERIOR_CENTER : Zone.INTERIOR_RIGHT;
                            ShotResult result = (e % 3 == 0) ? ShotResult.TOP_LEFT
                                    : (e % 3 == 1) ? ShotResult.CENTER : ShotResult.BOTTOM_RIGHT;
                            boolean isGoal = (e % 2 == 1); // Odd shots are goals

                            // Update goalkeeper stats
                            updateGoalkeeperZoneStats(userGkZoneStats, zone, isGoal);
                            updateGoalkeeperResultStats(userGkResultStats, result, isGoal);
                        }
                    }
                }

                // Set foul and turnover stats based on specific users
                if (userIndex == 3) {
                    userFoulCount.add(new FoulCount(FoulType.FOUL, 1L));
                }
                if (userIndex == 4) {
                    userFoulCount.add(new FoulCount(FoulType.WALKING, 1L));
                }
                if (userIndex == 5) {
                    userTurnoverCount.add(new TurnoverCount(TurnoverReason.BAD_PASS, 1L));
                }
                if (userIndex == 6) {
                    userTurnoverCount.add(new TurnoverCount(TurnoverReason.BAD_CONTROL, 1L));
                }

                assignmentStats.setGoals(userGoals);
                assignmentStats.setShotZoneGoalPercentage(userShotZoneStats);
                assignmentStats.setShotResultGoalPercentage(userShotResultStats);
                assignmentStats.setGoalkeeperSavesPerShotZone(userGkZoneStats);
                assignmentStats.setGoalkeeperSavesPerShotResult(userGkResultStats);
                assignmentStats.setFoulCount(userFoulCount);
                assignmentStats.setTurnovers(userTurnoverCount);

                expectedMatchAssignmentStats.put(key, assignmentStats);
            }
        }

        // Compute expectedTeamStats from expectedMemberStats
        expectedTeamStats = new TeamStatsDto();
        expectedTeamStats.setMatchesPlayed(5);
        expectedTeamStats.setWins(0);
        expectedTeamStats.setLosses(0);
        expectedTeamStats.setDraws(5);

        // Aggregate shotZoneStats
        Map<Zone, Long> zoneGoals = new HashMap<>();
        Map<Zone, Long> zoneMisses = new HashMap<>();
        for (TeamMemberStatsDto dto : expectedMemberStats.values()) {
            for (ShotZoneStats sz : dto.getShotZoneStats()) {
                zoneGoals.merge(sz.getShotZone(), sz.getGoals(), Long::sum);
                zoneMisses.merge(sz.getShotZone(), sz.getMisses(), Long::sum);
            }
        }
        List<ShotZoneStats> shotZoneStats = zoneGoals.entrySet().stream()
                .map(e -> new ShotZoneStats(e.getKey(), e.getValue(), zoneMisses.get(e.getKey())))
                .toList();
        expectedTeamStats.setShotZoneStats(shotZoneStats);

        // Aggregate shotResultStats
        Map<ShotResult, Long> resultGoals = new HashMap<>();
        Map<ShotResult, Long> resultMisses = new HashMap<>();
        for (TeamMemberStatsDto dto : expectedMemberStats.values()) {
            for (ShotResultStats sr : dto.getShotResultStats()) {
                resultGoals.merge(sr.getShotResult(), sr.getGoals(), Long::sum);
                resultMisses.merge(sr.getShotResult(), sr.getMisses(), Long::sum);
            }
        }
        List<ShotResultStats> shotResultStats = resultGoals.entrySet().stream()
                .map(e -> new ShotResultStats(e.getKey(), e.getValue(), resultMisses.get(e.getKey())))
                .toList();
        expectedTeamStats.setShotResultStats(shotResultStats);

        // Aggregate goalkeeperSavesPerShotZone
        Map<Zone, Long> gkZoneSaves = new HashMap<>();
        Map<Zone, Long> gkZoneAllowed = new HashMap<>();
        for (TeamMemberStatsDto dto : expectedMemberStats.values()) {
            for (GoalkeeperSavesPerShotZone gz : dto.getGoalkeeperSavesPerShotZone()) {
                gkZoneSaves.merge(gz.getShotZone(), gz.getSaves(), Long::sum);
                gkZoneAllowed.merge(gz.getShotZone(), gz.getGoalsAllowed(), Long::sum);
            }
        }
        List<GoalkeeperSavesPerShotZone> gkZoneStats = gkZoneSaves.entrySet().stream()
                .map(e -> new GoalkeeperSavesPerShotZone(e.getKey(), e.getValue(), gkZoneAllowed.get(e.getKey())))
                .toList();
        expectedTeamStats.setGoalkeeperSavesPerShotZone(gkZoneStats);

        // Aggregate goalkeeperSavesPerShotResult
        Map<ShotResult, Long> gkResultSaves = new HashMap<>();
        Map<ShotResult, Long> gkResultAllowed = new HashMap<>();
        for (TeamMemberStatsDto dto : expectedMemberStats.values()) {
            for (GoalkeeperSavesPerShotResult gr : dto.getGoalkeeperSavesPerShotResult()) {
                gkResultSaves.merge(gr.getShotResult(), gr.getSaves(), Long::sum);
                gkResultAllowed.merge(gr.getShotResult(), gr.getGoalsAllowed(), Long::sum);
            }
        }
        List<GoalkeeperSavesPerShotResult> gkResultStats = gkResultSaves.entrySet().stream()
                .map(e -> new GoalkeeperSavesPerShotResult(e.getKey(), e.getValue(), gkResultAllowed.get(e.getKey())))
                .toList();
        expectedTeamStats.setGoalkeeperSavesPerShotResult(gkResultStats);

        // Aggregate foulCount
        Map<FoulType, Long> foulCounts = new HashMap<>();
        for (TeamMemberStatsDto dto : expectedMemberStats.values()) {
            for (FoulCount fc : dto.getFoulCount()) {
                foulCounts.merge(fc.getFoulType(), fc.getCount(), Long::sum);
            }
        }
        List<FoulCount> foulCount = foulCounts.entrySet().stream()
                .map(e -> new FoulCount(e.getKey(), e.getValue()))
                .toList();
        expectedTeamStats.setFoulCount(foulCount);

        expectedTeamStats.setTurnoverPerMatch(2.0);

        // Create empty scenario with no events
        populateEmptyScenario();
    }

    public static TeamMemberStatsDto getExpectedTeamMemberStatsDto(Long userId) {
        return expectedMemberStats.get(userId);
    }

    public static TeamStatsDto getExpectedMainTeamStatsDto() {
        return expectedTeamStats;
    }

    private static void updateShotZoneStats(List<ShotZoneStats> stats, Zone zone, boolean isGoal) {
        for (ShotZoneStats sz : stats) {
            if (sz.getShotZone().equals(zone)) {
                if (isGoal) {
                    sz.setGoals(sz.getGoals() + 1);
                } else {
                    sz.setMisses(sz.getMisses() + 1);
                }
                return;
            }
        }
        // If not found, add new entry
        stats.add(new ShotZoneStats(zone, isGoal ? 1L : 0L, isGoal ? 0L : 1L));
    }

    private static void updateShotResultStats(List<ShotResultStats> stats, ShotResult result, boolean isGoal) {
        for (ShotResultStats sr : stats) {
            if (sr.getShotResult().equals(result)) {
                if (isGoal) {
                    sr.setGoals(sr.getGoals() + 1);
                } else {
                    sr.setMisses(sr.getMisses() + 1);
                }
                return;
            }
        }
        // If not found, add new entry
        stats.add(new ShotResultStats(result, isGoal ? 1L : 0L, isGoal ? 0L : 1L));
    }

    private static void updateGoalkeeperZoneStats(List<GoalkeeperSavesPerShotZone> stats, Zone zone, boolean isGoal) {
        for (GoalkeeperSavesPerShotZone gz : stats) {
            if (gz.getShotZone().equals(zone)) {
                if (isGoal) {
                    gz.setGoalsAllowed(gz.getGoalsAllowed() + 1);
                } else {
                    gz.setSaves(gz.getSaves() + 1);
                }
                return;
            }
        }
        // If not found, add new entry
        stats.add(new GoalkeeperSavesPerShotZone(zone, isGoal ? 0L : 1L, isGoal ? 1L : 0L));
    }

    private static void updateGoalkeeperResultStats(List<GoalkeeperSavesPerShotResult> stats, ShotResult result,
            boolean isGoal) {
        for (GoalkeeperSavesPerShotResult gr : stats) {
            if (gr.getShotResult().equals(result)) {
                if (isGoal) {
                    gr.setGoalsAllowed(gr.getGoalsAllowed() + 1);
                } else {
                    gr.setSaves(gr.getSaves() + 1);
                }
                return;
            }
        }
        // If not found, add new entry
        stats.add(new GoalkeeperSavesPerShotResult(result, isGoal ? 0L : 1L, isGoal ? 1L : 0L));
    }

    public static MatchStatsDto getExpectedMatchStatsDto(Long matchId) {
        return expectedMatchStats.get(matchId);
    }

    public static MatchAssignmentStatsDto getExpectedMatchAssignmentStatsDto(Long matchId, Long userId) {
        String key = matchId + "-" + userId;
        return expectedMatchAssignmentStats.get(key);
    }

    private void populateEmptyScenario() {
        // Empty institution
        Institution emptyInstitution = new Institution();
        emptyInstitution.setName("Empty Institution");
        emptyInstitution = institutionRepository.save(emptyInstitution);
        EMPTY_INSTITUTION = emptyInstitution;

        // Empty team
        Team emptyTeam = new Team();
        emptyTeam.setName("Empty Team");
        emptyTeam.setInstitution(emptyInstitution);
        emptyTeam = teamRepository.save(emptyTeam);
        EMPTY_TEAM = emptyTeam;

        // Empty match
        Match emptyMatch = new Match();
        emptyMatch.setOpponent("Empty Opponent");
        emptyMatch.setDatetime(LocalDateTime.now());
        emptyMatch.setLocation("Empty Stadium");
        emptyMatch.setTeam(emptyTeam);
        emptyMatch = matchRepository.save(emptyMatch);
        EMPTY_MATCH = emptyMatch;

        // Empty member
        User emptyMember = new User("empty-member-sub", "Empty Member", "empty@empty.com", LocalDate.of(2000, 1, 1));
        emptyMember = userRepository.save(emptyMember);
        EMPTY_MEMBER = emptyMember;
        EMPTY_MEMBER_SUB = emptyMember.getSub();

        // Empty player
        User emptyPlayer = new User("empty-player-sub", "Empty Player", "player@empty.com", LocalDate.of(2000, 1, 2));
        emptyPlayer = userRepository.save(emptyPlayer);
        EMPTY_PLAYER = emptyPlayer;

        // Add empty member to team
        TeamMember emptyTeamMember = new TeamMember();
        TeamMemberId emptyMemberId = new TeamMemberId();
        emptyMemberId.setTeamId(emptyTeam.getId());
        emptyMemberId.setUserId(emptyMember.getId());
        emptyTeamMember.setId(emptyMemberId);
        emptyTeamMember.setTeam(emptyTeam);
        emptyTeamMember.setUser(emptyMember);
        emptyTeamMember.setShirtNumber(99);
        emptyTeamMember.setTeamRole(TeamRole.PLAYER);
        teamMemberRepository.save(emptyTeamMember);

        // Add empty player to team
        TeamMember emptyTeamPlayer = new TeamMember();
        TeamMemberId emptyPlayerId = new TeamMemberId();
        emptyPlayerId.setTeamId(emptyTeam.getId());
        emptyPlayerId.setUserId(emptyPlayer.getId());
        emptyTeamPlayer.setId(emptyPlayerId);
        emptyTeamPlayer.setTeam(emptyTeam);
        emptyTeamPlayer.setUser(emptyPlayer);
        emptyTeamPlayer.setShirtNumber(98);
        emptyTeamPlayer.setTeamRole(TeamRole.PLAYER);
        teamMemberRepository.save(emptyTeamPlayer);

        // Add empty player to match assignment
        Assignment emptyAssignment = new Assignment();
        AssignmentId emptyAssignmentId = new AssignmentId();
        emptyAssignmentId.setUserId(emptyPlayer.getId());
        emptyAssignmentId.setMatchId(emptyMatch.getId());
        emptyAssignment.setId(emptyAssignmentId);
        emptyAssignment.setUser(emptyPlayer);
        emptyAssignment.setMatch(emptyMatch);
        assignmentRepository.save(emptyAssignment);

        // Add members to institution
        InstitutionMember emptyInstMember = new InstitutionMember();
        InstitutionMemberId emptyInstMemberId = new InstitutionMemberId();
        emptyInstMemberId.setInstitutionId(emptyInstitution.getId());
        emptyInstMemberId.setUserId(emptyMember.getId());
        emptyInstMember.setId(emptyInstMemberId);
        emptyInstMember.setUser(emptyMember);
        emptyInstMember.setInstitution(emptyInstitution);
        emptyInstMember.setRole(InstitutionRole.MEMBER);
        institutionMemberRepository.save(emptyInstMember);

        InstitutionMember emptyInstPlayer = new InstitutionMember();
        InstitutionMemberId emptyInstPlayerId = new InstitutionMemberId();
        emptyInstPlayerId.setInstitutionId(emptyInstitution.getId());
        emptyInstPlayerId.setUserId(emptyPlayer.getId());
        emptyInstPlayer.setId(emptyInstPlayerId);
        emptyInstPlayer.setUser(emptyPlayer);
        emptyInstPlayer.setInstitution(emptyInstitution);
        emptyInstPlayer.setRole(InstitutionRole.MEMBER);
        institutionMemberRepository.save(emptyInstPlayer);

        // Initialize expected empty DTOs
        expectedEmptyTeamStats = new TeamStatsDto();
        expectedEmptyTeamStats.setWins(0);
        expectedEmptyTeamStats.setLosses(0);
        expectedEmptyTeamStats.setDraws(0);
        expectedEmptyTeamStats.setMatchesPlayed(0);
        expectedEmptyTeamStats.setShotZoneStats(new ArrayList<>());
        expectedEmptyTeamStats.setShotResultStats(new ArrayList<>());
        expectedEmptyTeamStats.setGoalkeeperSavesPerShotZone(new ArrayList<>());
        expectedEmptyTeamStats.setGoalkeeperSavesPerShotResult(new ArrayList<>());
        expectedEmptyTeamStats.setFoulCount(new ArrayList<>());
        expectedEmptyTeamStats.setTurnoverPerMatch(0.0);

        expectedEmptyTeamMemberStats = new TeamMemberStatsDto();
        expectedEmptyTeamMemberStats.setGoals(0);
        expectedEmptyTeamMemberStats.setMatchesPlayed(0);
        expectedEmptyTeamMemberStats.setShotZoneStats(new ArrayList<>());
        expectedEmptyTeamMemberStats.setShotResultStats(new ArrayList<>());
        expectedEmptyTeamMemberStats.setGoalkeeperSavesPerShotZone(new ArrayList<>());
        expectedEmptyTeamMemberStats.setGoalkeeperSavesPerShotResult(new ArrayList<>());
        expectedEmptyTeamMemberStats.setFoulCount(new ArrayList<>());

        expectedEmptyMatchStats = new MatchStatsDto();
        expectedEmptyMatchStats.setHomeGoals(0);
        expectedEmptyMatchStats.setAwayGoals(0);
        expectedEmptyMatchStats.setShotZoneStats(new ArrayList<>());
        expectedEmptyMatchStats.setShotResultStats(new ArrayList<>());
        expectedEmptyMatchStats.setGoalkeeperSavesPerShotZone(new ArrayList<>());
        expectedEmptyMatchStats.setGoalkeeperSavesPerShotResult(new ArrayList<>());
        expectedEmptyMatchStats.setFoulCount(new ArrayList<>());
        expectedEmptyMatchStats.setTurnovers(new ArrayList<>());

        expectedEmptyMatchAssignmentStats = new MatchAssignmentStatsDto();
        expectedEmptyMatchAssignmentStats.setGoals(0);
        expectedEmptyMatchAssignmentStats.setShotZoneGoalPercentage(new ArrayList<>());
        expectedEmptyMatchAssignmentStats.setShotResultGoalPercentage(new ArrayList<>());
        expectedEmptyMatchAssignmentStats.setGoalkeeperSavesPerShotZone(new ArrayList<>());
        expectedEmptyMatchAssignmentStats.setGoalkeeperSavesPerShotResult(new ArrayList<>());
        expectedEmptyMatchAssignmentStats.setFoulCount(new ArrayList<>());
        expectedEmptyMatchAssignmentStats.setTurnovers(new ArrayList<>());
    }

    public static TeamStatsDto getExpectedEmptyTeamStatsDto() {
        return expectedEmptyTeamStats;
    }

    public static TeamMemberStatsDto getExpectedEmptyTeamMemberStatsDto() {
        return expectedEmptyTeamMemberStats;
    }

    public static MatchStatsDto getExpectedEmptyMatchStatsDto() {
        return expectedEmptyMatchStats;
    }

    public static MatchAssignmentStatsDto getExpectedEmptyMatchAssignmentStatsDto() {
        return expectedEmptyMatchAssignmentStats;
    }
}
