package ru.yandex.practicum.gym;

import java.util.*;
import java.util.stream.Collectors;

public class Timetable {

    private final Map<DayOfWeek, Map<TimeOfDay, List<TrainingSession>>> timetable;
    private static final Comparator<TrainingSession> TRAINING_SESSION_COMPARATOR = new Comparator<>() {
        @Override
        public int compare(TrainingSession s1, TrainingSession s2) {
            TimeOfDay t1 = s1.getTimeOfDay();
            TimeOfDay t2 = s2.getTimeOfDay();
            if (t1.getHours() != t2.getHours()) {
                return t1.getHours() - t2.getHours();
            }
            return t1.getMinutes() - t2.getMinutes();
        }
    };

    public Timetable() {
        this.timetable = new HashMap<>();

        //Лучше наверное сразу проинициализировать дни
        for (DayOfWeek day : DayOfWeek.values()) {
            timetable.put(day, new TreeMap<>());
        }
    }

    // Требуемая сложность отсутствует
    public void addNewTrainingSession(TrainingSession trainingSession) {
        DayOfWeek day = trainingSession.getDayOfWeek();
        TimeOfDay time = trainingSession.getTimeOfDay();

        // Добавляем в основную структуру
        Map<TimeOfDay, List<TrainingSession>> daySchedule = timetable.get(day);
        if (!daySchedule.containsKey(time)) {
            daySchedule.put(time, new ArrayList<>());
        }
        daySchedule.get(time).add(trainingSession);

        List<TrainingSession> allSessions = getTrainingSessionsForDay(day);
        allSessions.add(trainingSession);

        // Сортируем с использованием компаратора
        allSessions.sort(TRAINING_SESSION_COMPARATOR);
    }

    // Требуемая сложность O(1)
    public List<TrainingSession> getTrainingSessionsForDay(DayOfWeek dayOfWeek) {
        try {
            return timetable.getOrDefault(dayOfWeek, Collections.emptyMap())
                    .values()
                    .stream()
                    .flatMap(List::stream)
                    .collect(Collectors.toList());
        } catch (NullPointerException e) {
            System.out.println("День недели не был задан!" + e.getMessage());
            return new ArrayList<>();
        }
    }

    // Допустимая сложность O(log(n)) или быстрее
    public List<TrainingSession> getTrainingSessionsForDayAndTime(DayOfWeek dayOfWeek, TimeOfDay timeOfDay) {
        try {
            return timetable.get(dayOfWeek).get(timeOfDay);
        } catch (NullPointerException e) {
            System.out.println("День недели или время не заданы!" + e.getMessage());
            return new ArrayList<>(); //возвращаю пустой список, наверное null было бы неверно
        }
    }

    // Возвращает Map<Тренер, КоличествоТренировок> отсортированный по убыванию
    public Map<Coach, Integer> getCountByCoaches() {
        List<Map.Entry<Coach, Integer>> list = getEntries();
        Map<Coach, Integer> sortedMap = new LinkedHashMap<>();

        // Сортируем по убыванию значений
        list.sort(new Comparator<>() {
            @Override
            public int compare(Map.Entry<Coach, Integer> coach1, Map.Entry<Coach, Integer> coach2) {
                return coach2.getValue().compareTo(coach1.getValue());
            }
        });

        for (Map.Entry<Coach, Integer> entry : list) {
            sortedMap.put(entry.getKey(), entry.getValue());
        }
        return sortedMap;
    }

    private List<Map.Entry<Coach, Integer>> getEntries() {
        Map<Coach, Integer> coachCount = new HashMap<>();

        for (DayOfWeek day : DayOfWeek.values()) {
            for (List<TrainingSession> sessions : timetable.get(day).values()) {
                for (TrainingSession session : sessions) {
                    Coach coach = session.getCoach();
                    coachCount.put(coach, coachCount.getOrDefault(coach, 0) + 1);
                }
            }
        }
        return new ArrayList<>(coachCount.entrySet());
    }
}
