package ru.yandex.practicum.gym;

import java.util.*;

public class Timetable {

    private final Map<DayOfWeek, Map<TimeOfDay, List<TrainingSession>>> timetable;
    private final Map<DayOfWeek, List<TrainingSession>> allSessionsByDay; //доп для получения всех тренировок
    private static final Comparator<TrainingSession> TRAINING_SESSION_COMPARATOR = new Comparator<TrainingSession>() {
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

    private static final Comparator<Map.Entry<Coach, Integer>> COACH_ENTRY_COMPARATOR =
            new Comparator<Map.Entry<Coach, Integer>>() {
                @Override
                public int compare(Map.Entry<Coach, Integer> e1, Map.Entry<Coach, Integer> e2) {
                    // По убыванию: если у второго больше, то он должен быть раньше
                    return e2.getValue().compareTo(e1.getValue());
                }
            };

    public Timetable() {
        this.timetable = new HashMap<>();
        this.allSessionsByDay = new HashMap<>();

        //Лучше наверное сразу проинициализировать дни
        for (DayOfWeek day : DayOfWeek.values()) {
            timetable.put(day, new TreeMap<>());
            allSessionsByDay.put(day, new ArrayList<>());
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

        // Добавляем в дополнительную структуру
        List<TrainingSession> allSessions = allSessionsByDay.get(day);
        allSessions.add(trainingSession);

        // Сортируем с использованием компаратора
        allSessions.sort(TRAINING_SESSION_COMPARATOR);
    }

    // Требуемая сложность O(1)
    public List<TrainingSession> getTrainingSessionsForDay(DayOfWeek dayOfWeek) {
        return allSessionsByDay.get(dayOfWeek);
    }

    // Допустимая сложность O(log(n)) или быстрее
    public List<TrainingSession> getTrainingSessionsForDayAndTime(DayOfWeek dayOfWeek, TimeOfDay timeOfDay) {
        return timetable.get(dayOfWeek).get(timeOfDay);
    }

    // Возвращает Map<Тренер, КоличествоТренировок> отсортированный по убыванию
    public Map<Coach, Integer> getCountByCoaches() {
        List<Map.Entry<Coach, Integer>> list = getEntries();

        // Сортируем с помощью компаратора по убыванию значений
        list.sort(COACH_ENTRY_COMPARATOR);

        // Создаем LinkedHashMap для сохранения порядка
        Map<Coach, Integer> sortedMap = new LinkedHashMap<>();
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
