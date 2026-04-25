package ru.yandex.practicum.gym;
import java.util.*;

public class Timetable {

    private final Map<DayOfWeek, Map<TimeOfDay, List<TrainingSession>>> timetable;
    private final Map<DayOfWeek, List<TrainingSession>> allSessionsByDay; //доп для получения всех тренировок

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
        allSessions.sort(new Comparator<TrainingSession>() {
            @Override
            public int compare(TrainingSession s1, TrainingSession s2) {
                TimeOfDay t1 = s1.getTimeOfDay();
                TimeOfDay t2 = s2.getTimeOfDay();
                if (t1.getHours() != t2.getHours()) {
                    return t1.getHours() - t2.getHours();
                }
                return t1.getMinutes() - t2.getMinutes();
            }
        });
    }

    // Требуемая сложность O(1)
    public List<TrainingSession> getTrainingSessionsForDay(DayOfWeek dayOfWeek) {
        List<TrainingSession> result = new ArrayList<>();
        List<TrainingSession> sessions = allSessionsByDay.get(dayOfWeek);
        for (TrainingSession session : sessions) {
            result.add(session);
        }
        return result;
    }

    // Допустимая сложность O(log(n)) или быстрее
    public List<TrainingSession> getTrainingSessionsForDayAndTime(DayOfWeek dayOfWeek, TimeOfDay timeOfDay) {
        Map<TimeOfDay, List<TrainingSession>> daySchedule = timetable.get(dayOfWeek);
        if (daySchedule.containsKey(timeOfDay)) {
            List<TrainingSession> result = new ArrayList<>();
            List<TrainingSession> sessions = daySchedule.get(timeOfDay);
            for (TrainingSession session : sessions) {
                result.add(session);
            }
            return result;
        }
        return new ArrayList<>();
    }

    // Возвращает Map<Тренер, КоличествоТренировок> отсортированный по убыванию
    public Map<Coach, Integer> getCountByCoaches() {
        List<Map.Entry<Coach, Integer>> list = getEntries();

        // Сортируем с помощью компаратора по убыванию значений
        list.sort(new Comparator<Map.Entry<Coach, Integer>>() {
            @Override
            public int compare(Map.Entry<Coach, Integer> e1, Map.Entry<Coach, Integer> e2) {
                // По убыванию: если у второго больше, то он должен быть раньше
                return e2.getValue().compareTo(e1.getValue());
            }
        });

        // Создаем LinkedHashMap для сохранения порядка
        Map<Coach, Integer> sortedMap = new LinkedHashMap<>();
        for (Map.Entry<Coach, Integer> entry : list) {
            sortedMap.put(entry.getKey(), entry.getValue());
        }

        return sortedMap;
    }

    private List<Map.Entry<Coach, Integer>> getEntries() {
        Map<Coach, Integer> coachCount = new HashMap<>();

        // Подсчитываем тренировки для каждого тренера
        for (Map<TimeOfDay, List<TrainingSession>> daySchedule : timetable.values()) {
            for (List<TrainingSession> sessions : daySchedule.values()) {
                for (TrainingSession session : sessions) {
                    Coach coach = session.getCoach();
                    if (coachCount.containsKey(coach)) {
                        coachCount.put(coach, coachCount.get(coach) + 1);
                    } else {
                        coachCount.put(coach, 1);
                    }
                }
            }
        }

        // Сортируем по убыванию количества с использованием компаратора
        return new ArrayList<>(coachCount.entrySet());
    }
}
