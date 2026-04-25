package ru.yandex.practicum.gym;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.*;

public class TimetableTest {
    private static Group group;
    private static Group groupAdult;
    private static Group groupChild;
    private static Group groupYoga;
    private static Group groupPilates;
    //--------------------------

    private static Coach coachVeselov;
    private static Coach coachSemyonov;
    private static Coach coachIvanov;
    private static Coach coachPetrov;
    private static Coach coachSidorov;
    private static Coach coachShmotkov;


    @BeforeAll
    public static void beforeAll() {
        group = new Group("Танцы для детей", Age.CHILD, 60);
        groupAdult = new Group("Акробатика для взрослых", Age.ADULT, 90);
        groupChild = new Group("Акробатика для детей", Age.CHILD, 60);
        groupYoga = new Group("Йога", Age.ADULT, 60);
        groupPilates = new Group("Пилатес", Age.ADULT, 45);

        coachVeselov = new Coach("Веселов", "Николай", "Сергеевич");
        coachSemyonov = new Coach("Семёнов", "Владимир", "Константинович");
        coachIvanov = new Coach("Иванов", "Иван", "Иванович");
        coachPetrov = new Coach("Петров", "Пётр", "Петрович");
        coachSidorov = new Coach("Сидоров", "Сидор", "Сидорович");
        coachShmotkov = new Coach("Шмотков", "Владимир", "Владимирович");
    }

    @Test
    void testGetTrainingSessionsForDaySingleSession() {
        Timetable timetable = new Timetable();
        TrainingSession singleTrainingSession = new TrainingSession(group, coachVeselov,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));

        timetable.addNewTrainingSession(singleTrainingSession);

        //Проверить, что за понедельник вернулось одно занятие
        List<TrainingSession> trainingSessionsForDay = timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY);
        Assertions.assertEquals(1, trainingSessionsForDay.size());

        //Проверить, что за вторник не вернулось занятий
        trainingSessionsForDay = timetable.getTrainingSessionsForDay(DayOfWeek.THURSDAY);
        Assertions.assertEquals(0, trainingSessionsForDay.size());
    }

    @Test
    void testGetTrainingSessionsForDayMultipleSessions() {
        Timetable timetable = new Timetable();
        TrainingSession thursdayAdultTrainingSession = new TrainingSession(groupAdult, coachSemyonov,
                DayOfWeek.THURSDAY, new TimeOfDay(20, 0));

        timetable.addNewTrainingSession(thursdayAdultTrainingSession);


        TrainingSession mondayChildTrainingSession = new TrainingSession(groupChild, coachVeselov,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));
        TrainingSession thursdayChildTrainingSession = new TrainingSession(groupChild, coachVeselov,
                DayOfWeek.THURSDAY, new TimeOfDay(13, 0));
        TrainingSession saturdayChildTrainingSession = new TrainingSession(groupChild, coachVeselov,
                DayOfWeek.SATURDAY, new TimeOfDay(10, 0));

        timetable.addNewTrainingSession(mondayChildTrainingSession);
        timetable.addNewTrainingSession(thursdayChildTrainingSession);
        timetable.addNewTrainingSession(saturdayChildTrainingSession);

        // Проверить, что за понедельник вернулось одно занятие
        List<TrainingSession> trainingSessionsForDay = timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY);
        Assertions.assertEquals(1, trainingSessionsForDay.size());

        // Проверить, что за четверг вернулось два занятия в правильном порядке: сначала в 13:00, потом в 20:00
        List<TrainingSession> thursdaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.THURSDAY);
        Assertions.assertEquals(2, thursdaySessions.size());

        // Проверяем порядок
        Assertions.assertEquals(new TimeOfDay(13, 0), thursdaySessions.get(0).getTimeOfDay(),
                "Первой должна быть тренировка в 13:00");
        Assertions.assertEquals(new TimeOfDay(20, 0), thursdaySessions.get(1).getTimeOfDay(),
                "Второй должна быть тренировка в 20:00");

        // Проверяем, что это именно те тренировки
        Assertions.assertEquals(thursdayChildTrainingSession, thursdaySessions.get(0));
        Assertions.assertEquals(thursdayAdultTrainingSession, thursdaySessions.get(1));

        // Проверить, что за вторник не вернулось занятий
        trainingSessionsForDay = timetable.getTrainingSessionsForDay(DayOfWeek.TUESDAY);
        Assertions.assertEquals(0, trainingSessionsForDay.size());

    }

    @Test
    void testGetTrainingSessionsForDayAndTime() {
        Timetable timetable = new Timetable();

        TrainingSession singleTrainingSession = new TrainingSession(group, coachVeselov,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));

        timetable.addNewTrainingSession(singleTrainingSession);

        //Проверить, что за понедельник в 13:00 вернулось одно занятие
        List<TrainingSession> trainingsForMonday = timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY);
        Assertions.assertEquals(1, trainingsForMonday.size());

        Assertions.assertEquals(new TimeOfDay(13, 0), trainingsForMonday.getFirst().getTimeOfDay());

        //Проверить, что за понедельник в 14:00 не вернулось занятий
        List<TrainingSession> trainingsForMondayByTime = timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY,
                new TimeOfDay(14, 0));
        Assertions.assertTrue(trainingsForMondayByTime.isEmpty());
    }

    //Один тренер, который ведёт несколько тренировок
    @Test
    void testGetCountByCoachesSingleCoach() {
        Timetable timetable = new Timetable();

        // Добавляем 5 тренировок этого тренера в разные дни
        timetable.addNewTrainingSession(new TrainingSession(groupPilates, coachIvanov,
                DayOfWeek.MONDAY, new TimeOfDay(10, 0)));
        timetable.addNewTrainingSession(new TrainingSession(groupPilates, coachIvanov,
                DayOfWeek.WEDNESDAY, new TimeOfDay(10, 0)));
        timetable.addNewTrainingSession(new TrainingSession(groupPilates, coachIvanov,
                DayOfWeek.FRIDAY, new TimeOfDay(10, 0)));
        timetable.addNewTrainingSession(new TrainingSession(groupYoga, coachIvanov,
                DayOfWeek.TUESDAY, new TimeOfDay(18, 0)));
        timetable.addNewTrainingSession(new TrainingSession(groupYoga, coachIvanov,
                DayOfWeek.THURSDAY, new TimeOfDay(18, 0)));

        // Получаем статистику
        Map<Coach, Integer> stats = timetable.getCountByCoaches();

        // Проверяем размер: должен быть 1 тренер
        Assertions.assertEquals(1, stats.size());

        // Проверяем количество тренировок для тренера
        Assertions.assertTrue(stats.containsKey(coachIvanov));
        Assertions.assertEquals(5, stats.get(coachIvanov));

        System.out.println("ПОДСЧЁТ КОЛИЧЕСТВА ТРЕНИРОВОК ТЕСТ 1 (Один тренер):");
        for (Map.Entry<Coach, Integer> entry : stats.entrySet()) {
            System.out.println("   " + entry.getKey().getSurname() + " - " + entry.getValue() + " тренировок");
        }
    }

    //Проверка с несколькими тренерами и разным количеством тренировок
    @Test
    void testGetCountByCoachesMultipleCoachesDifferentCounts() {
        Timetable timetable = new Timetable();

        // Тренер Петров - 3 тренировки
        timetable.addNewTrainingSession(new TrainingSession(groupAdult, coachPetrov,
                DayOfWeek.MONDAY, new TimeOfDay(10, 0)));
        timetable.addNewTrainingSession(new TrainingSession(groupChild, coachPetrov,
                DayOfWeek.WEDNESDAY, new TimeOfDay(10, 0)));
        timetable.addNewTrainingSession(new TrainingSession(groupYoga, coachPetrov,
                DayOfWeek.FRIDAY, new TimeOfDay(15, 0)));

        // Тренер Сидоров - 1 тренировка
        timetable.addNewTrainingSession(new TrainingSession(groupPilates, coachSidorov,
                DayOfWeek.TUESDAY, new TimeOfDay(18, 0)));

        // Тренер Кузьмин - 2 тренировки
        timetable.addNewTrainingSession(new TrainingSession(groupChild, coachShmotkov,
                DayOfWeek.THURSDAY, new TimeOfDay(16, 0)));
        timetable.addNewTrainingSession(new TrainingSession(group, coachShmotkov,
                DayOfWeek.SATURDAY, new TimeOfDay(12, 0)));

        // Получаем статистику
        Map<Coach, Integer> stats = timetable.getCountByCoaches();

        // Проверяем размер: должно быть 3 тренера
        Assertions.assertEquals(3, stats.size());

        // Проверяем, что все тренеры присутствуют
        Assertions.assertTrue(stats.containsKey(coachPetrov));
        Assertions.assertTrue(stats.containsKey(coachSidorov));
        Assertions.assertTrue(stats.containsKey(coachShmotkov));

        // Проверяем правильность количества тренировок
        Assertions.assertEquals(3, stats.get(coachPetrov));
        Assertions.assertEquals(1, stats.get(coachSidorov));
        Assertions.assertEquals(2, stats.get(coachShmotkov));

        // Проверяем порядок сортировки (по убыванию)
        List<Map.Entry<Coach, Integer>> entries = new ArrayList<>(stats.entrySet());
        Assertions.assertEquals(3, entries.get(0).getValue()); // Петров - 3 (первый)
        Assertions.assertEquals(2, entries.get(1).getValue()); // Кузьмин - 2 (второй)
        Assertions.assertEquals(1, entries.get(2).getValue()); // Сидоров - 1 (третий)

        System.out.println("\nПОДСЧЁТ КОЛИЧЕСТВА ТРЕНИРОВОК ТЕСТ 2 (Несколько тренеров с разным количеством):");
        int rank = 1;
        for (Map.Entry<Coach, Integer> entry : stats.entrySet()) {
            System.out.println("   " + rank++ + ". " + entry.getKey().getSurname() +
                    " - " + entry.getValue() + " тренировок");
        }
    }

    // ТЕСТ 3: Проверяем тренеров если количество тренировок одинаковое
    @Test
    void testGetCountByCoachesEqualCounts() {
        Timetable timetable = new Timetable();

        // Создаём четырёх тренеров
        Coach coachVolkov = new Coach("Волков", "Владимир", "Владимирович");   // 2 тренировки
        Coach coachSokolov = new Coach("Соколов", "Сергей", "Сергеевич");      // 2 тренировки
        Coach coachOrlov = new Coach("Орлов", "Олег", "Олегович");             // 2 тренировки
        Coach coachVorobiev = new Coach("Воробьев", "Виктор", "Викторович");   // 1 тренировка

        // Тренер Волков - 2 тренировки
        timetable.addNewTrainingSession(new TrainingSession(group, coachVolkov,
                DayOfWeek.MONDAY, new TimeOfDay(9, 0)));
        timetable.addNewTrainingSession(new TrainingSession(groupChild, coachVolkov,
                DayOfWeek.WEDNESDAY, new TimeOfDay(14, 0)));

        // Тренер Соколов - 2 тренировки
        timetable.addNewTrainingSession(new TrainingSession(groupPilates, coachSokolov,
                DayOfWeek.TUESDAY, new TimeOfDay(11, 0)));
        timetable.addNewTrainingSession(new TrainingSession(groupAdult, coachSokolov,
                DayOfWeek.THURSDAY, new TimeOfDay(16, 0)));

        // Тренер Орлов - 2 тренировки
        timetable.addNewTrainingSession(new TrainingSession(groupYoga, coachOrlov,
                DayOfWeek.FRIDAY, new TimeOfDay(10, 0)));
        timetable.addNewTrainingSession(new TrainingSession(groupPilates, coachOrlov,
                DayOfWeek.SATURDAY, new TimeOfDay(13, 0)));

        // Тренер Воробьев - 1 тренировка
        timetable.addNewTrainingSession(new TrainingSession(groupAdult, coachVorobiev,
                DayOfWeek.SUNDAY, new TimeOfDay(12, 0)));

        // Получаем статистику
        Map<Coach, Integer> stats = timetable.getCountByCoaches();

        // Проверяем размер: должно быть 4 тренера
        Assertions.assertEquals(4, stats.size());

        // Порядок сортировки - сначала все с 2 тренировками, потом с 1
        List<Map.Entry<Coach, Integer>> entries = new ArrayList<>(stats.entrySet());

        // Первые три тренера должны иметь по 2 тренировки
        Assertions.assertEquals(2, entries.get(0).getValue());
        Assertions.assertEquals(2, entries.get(1).getValue());
        Assertions.assertEquals(2, entries.get(2).getValue());

        // Последний тренер должен иметь 1 тренировку
        Assertions.assertEquals(1, entries.get(3).getValue());

        System.out.println("\nПОДСЧЁТ КОЛИЧЕСТВА ТРЕНИРОВОК ТЕСТ 3 (Тренеры с одинаковым количеством тренировок):");
        int rank = 1;
        for (Map.Entry<Coach, Integer> entry : stats.entrySet()) {
            System.out.println("   " + rank++ + ". " + entry.getKey().getSurname() +
                    " - " + entry.getValue() + " тренировок");
        }
        System.out.println();
    }
}
