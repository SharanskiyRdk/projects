package ru.itis.servlets.training;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.itis.model.Task;
import ru.itis.model.TaskType;
import ru.itis.repository.TaskRepository;
import ru.itis.repository.TaskTypeRepository;
import ru.itis.repository.impl.TaskRepositoryImpl;
import ru.itis.repository.impl.TaskTypeRepositoryImpl;
import ru.itis.utils.PropertyReader;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet("/trainer")
public class TrainerServlet extends HttpServlet {
    private TaskTypeRepository taskTypeRepository;
    private TaskRepository taskRepository;

    @Override
    public void init() {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(PropertyReader.get("db.url"));
        dataSource.setUsername(PropertyReader.get("db.username"));
        dataSource.setPassword(PropertyReader.get("db.password"));
        dataSource.setDriverClassName(PropertyReader.get("db.driver"));
        dataSource.setMaximumPoolSize(10);
        dataSource.setMinimumIdle(2);
        dataSource.setIdleTimeout(300000);
        dataSource.setConnectionTimeout(2000);

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        taskTypeRepository = new TaskTypeRepositoryImpl(jdbcTemplate);
        taskRepository = new TaskRepositoryImpl(jdbcTemplate);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session != null) {
            session.removeAttribute("variantTaskIds");
            session.removeAttribute("variantDifficultyMode");
            session.removeAttribute("variantFinished");
        }
//        if (session != null) {
//            Boolean finished = (Boolean) session.getAttribute("variantFinished");
//            if (finished != null && finished) {
//                String currentSubject = (String) session.getAttribute("currentSubject");
//                session.invalidate();
//                session = req.getSession(true);
//                if (currentSubject != null) {
//                    session.setAttribute("currentSubject", currentSubject);
//                }
//            }
//        }

        String subject = req.getParameter("subject");

        if (subject == null || subject.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/subjects");
            return;
        }

        try {
            List<TaskType> tasks = taskTypeRepository.findBySubject(subject);

            Map<Long, Map<String, Integer>> difficultyStats = new HashMap<>();
            Map<Long, String> mostFrequentDifficulty = new HashMap<>();

            for (TaskType taskType : tasks) {
                int actualCount = taskRepository.countByTaskType(taskType.getId());
                taskType.setExerciseCount(actualCount);

                Map<String, Integer> stats = taskRepository.getDifficultyStatsByTaskType(taskType.getId());
                difficultyStats.put(taskType.getId(), stats);

                String mostFrequent = determineMostFrequentDifficulty(stats);
                mostFrequentDifficulty.put(taskType.getId(), mostFrequent);
            }

            if (session != null) {
                session.setAttribute("currentSubject", subject);
            }

            Map<String, Integer> overallStats = calculateOverallStats(difficultyStats);

            req.setAttribute("subject", subject);
            req.setAttribute("tasks", tasks);
            req.setAttribute("difficultyStats", difficultyStats);
            req.setAttribute("mostFrequentDifficulty", mostFrequentDifficulty);
            req.setAttribute("overallStats", overallStats);

            RequestDispatcher dispatcher = req.getRequestDispatcher("/WEB-INF/views/trainer.jsp");
            dispatcher.forward(req, resp);

        } catch (Exception e) {
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Error loading subject: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        List<Task> selectedTasks = new ArrayList<>();
        Map<String, String[]> parameters = req.getParameterMap();
        List<String> errors = new ArrayList<>();

        String subject = req.getParameter("subject");
        String difficultyMode = req.getParameter("difficultyMode");

        if (difficultyMode == null || difficultyMode.isEmpty()) {
            difficultyMode = "balanced";
        }

        HttpSession session = req.getSession();
        if (subject != null) {
            session.setAttribute("currentSubject", subject);
        }

        boolean hasSelectedTasks = false;
        int totalSelectedCount = 0;

        for (String key : parameters.keySet()) {
            if (key.startsWith("count_")) {
                String taskTypeIdStr = key.substring("count_".length());
                String countStr = req.getParameter(key);

                if (countStr != null && !countStr.isEmpty()) {
                    int count = Integer.parseInt(countStr);
                    if (count > 0) {
                        hasSelectedTasks = true;
                        totalSelectedCount += count;
                        Long taskTypeId = Long.parseLong(taskTypeIdStr);

                        int availableCount = taskRepository.countByTaskType(taskTypeId);
                        if (count > availableCount) {
                            TaskType taskType = taskTypeRepository.findById(taskTypeId);
                            errors.add("Для задания " + taskType.getNumber() + " (" + taskType.getTopic() +
                                    ") доступно только " + availableCount + " заданий, а вы выбрали " + count);
                            count = availableCount;
                        }

                        if (count > 0) {
                            List<Task> tasks = getTasksWithDifficultyDistribution(taskTypeId, count, difficultyMode);
                            selectedTasks.addAll(tasks);
                        }
                    }
                }
            }
        }

        if (!hasSelectedTasks) {
            errors.add("Пожалуйста, выберите хотя бы одно задание для создания варианта");
        }

        if (totalSelectedCount > 50) {
            errors.add("Слишком много заданий выбрано. Максимально допустимое количество: 50");
        }

        if (!errors.isEmpty()) {
            String subjectParam = req.getParameter("subject");
            try {
                List<TaskType> tasks = taskTypeRepository.findBySubject(subjectParam);

                Map<Long, Map<String, Integer>> difficultyStats = new HashMap<>();
                Map<Long, String> mostFrequentDifficulty = new HashMap<>();

                for (TaskType taskType : tasks) {
                    int actualCount = taskRepository.countByTaskType(taskType.getId());
                    taskType.setExerciseCount(actualCount);

                    Map<String, Integer> stats = taskRepository.getDifficultyStatsByTaskType(taskType.getId());
                    difficultyStats.put(taskType.getId(), stats);
                    mostFrequentDifficulty.put(taskType.getId(), determineMostFrequentDifficulty(stats));
                }

                Map<String, Integer> overallStats = calculateOverallStats(difficultyStats);

                req.setAttribute("subject", subjectParam);
                req.setAttribute("tasks", tasks);
                req.setAttribute("difficultyStats", difficultyStats);
                req.setAttribute("mostFrequentDifficulty", mostFrequentDifficulty);
                req.setAttribute("overallStats", overallStats);
                req.setAttribute("errors", errors);
                req.setAttribute("selectedDifficultyMode", difficultyMode);

                RequestDispatcher dispatcher = req.getRequestDispatcher("/WEB-INF/views/trainer.jsp");
                dispatcher.forward(req, resp);
                return;

            } catch (Exception e) {
                e.printStackTrace();
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Error loading subject: " + e.getMessage());
                return;
            }
        }

        selectedTasks.sort(Comparator.comparing(task -> {
            try {
                TaskType taskType = taskTypeRepository.findById(task.getTaskTypeId());
                return taskType.getNumber();
            } catch (Exception e) {
                return 0;
            }
        }));

        session.setAttribute("variantTasks", selectedTasks);
        session.setAttribute("variantFinished", false);
        session.setAttribute("variantDifficultyMode", difficultyMode);

        req.getRequestDispatcher("/WEB-INF/views/variant.jsp").forward(req, resp);
    }

    private List<Task> getTasksWithDifficultyDistribution(Long taskTypeId, int totalCount, String difficultyMode) {
        List<Task> result = new ArrayList<>();

        int availableEasy = taskRepository.countByTaskTypeAndDifficulty(taskTypeId, "easy");
        int availableMedium = taskRepository.countByTaskTypeAndDifficulty(taskTypeId, "medium");
        int availableHard = taskRepository.countByTaskTypeAndDifficulty(taskTypeId, "hard");

        int easyCount, mediumCount, hardCount;

        switch (difficultyMode) {
            case "easy":
                // 60% легких, 30% средних, 10% сложных
                easyCount = (int) Math.round(totalCount * 0.6);
                mediumCount = (int) Math.round(totalCount * 0.3);
                hardCount = totalCount - easyCount - mediumCount;
                break;

            case "hard":
                // 20% легких, 30% средних, 50% сложных
                easyCount = (int) Math.round(totalCount * 0.2);
                mediumCount = (int) Math.round(totalCount * 0.3);
                hardCount = totalCount - easyCount - mediumCount;
                break;

            case "balanced":
            default:
                // 40% легких, 40% средних, 20% сложных
                easyCount = (int) Math.round(totalCount * 0.4);
                mediumCount = (int) Math.round(totalCount * 0.4);
                hardCount = totalCount - easyCount - mediumCount;
                break;
        }

        easyCount = Math.min(easyCount, availableEasy);
        mediumCount = Math.min(mediumCount, availableMedium);
        hardCount = Math.min(hardCount, availableHard);

        int remaining = totalCount - (easyCount + mediumCount + hardCount);
        while (remaining > 0) {
            boolean redistributed = false;

            if (availableMedium > mediumCount) {
                mediumCount++;
                redistributed = true;
            } else if (availableEasy > easyCount) {
                easyCount++;
                redistributed = true;
            } else if (availableHard > hardCount) {
                hardCount++;
                redistributed = true;
            }

            if (!redistributed) {
                break; // Больше заданий нет
            }
            remaining--;
        }

        if (easyCount > 0) {
            List<Task> easyTasks = taskRepository.findRandomTasksByTaskTypeAndDifficulty(taskTypeId, "easy", easyCount);
            result.addAll(easyTasks);
        }

        if (mediumCount > 0) {
            List<Task> mediumTasks = taskRepository.findRandomTasksByTaskTypeAndDifficulty(taskTypeId, "medium", mediumCount);
            result.addAll(mediumTasks);
        }

        if (hardCount > 0) {
            List<Task> hardTasks = taskRepository.findRandomTasksByTaskTypeAndDifficulty(taskTypeId, "hard", hardCount);
            result.addAll(hardTasks);
        }
        Collections.shuffle(result);
        return result;
    }

    private String determineMostFrequentDifficulty(Map<String, Integer> stats) {
        int easy = stats.getOrDefault("easy", 0);
        int medium = stats.getOrDefault("medium", 0);
        int hard = stats.getOrDefault("hard", 0);

        if (easy >= medium && easy >= hard) return "easy";
        if (medium >= easy && medium >= hard) return "medium";
        return "hard";
    }

    private Map<String, Integer> calculateOverallStats(Map<Long, Map<String, Integer>> difficultyStats) {
        Map<String, Integer> overall = new HashMap<>();
        overall.put("easy", 0);
        overall.put("medium", 0);
        overall.put("hard", 0);

        for (Map<String, Integer> stats : difficultyStats.values()) {
            overall.put("easy", overall.get("easy") + stats.getOrDefault("easy", 0));
            overall.put("medium", overall.get("medium") + stats.getOrDefault("medium", 0));
            overall.put("hard", overall.get("hard") + stats.getOrDefault("hard", 0));
        }
        return overall;
    }
}