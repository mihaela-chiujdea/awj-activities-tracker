/** Clasa pentru ActivityController
 * @author Chiujdea Mihaela
 * @version 12 Ianuarie 2026
 */
package com.example.awj_activities;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Controller
public class ActivityController {

    private final ActivityRepository activityRepository;

    public ActivityController(ActivityRepository activityRepository) {
        this.activityRepository = activityRepository;
    }

    @GetMapping("/activities")
    public String listActivities(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String q,
            Model model
    ) {
        List<Activity> activities = activityRepository.findAll();

        model.addAttribute("totalCount", activities.size());
        model.addAttribute("planificateCount", activities.stream().filter(a -> "PLANIFICATA".equals(a.getStatus())).count());
        model.addAttribute("inDesfasurareCount", activities.stream().filter(a -> "IN_DESFASURARE".equals(a.getStatus())).count());
        model.addAttribute("finalizateCount", activities.stream().filter(a -> "FINALIZATA".equals(a.getStatus())).count());

        long intarziate = activities.stream()
                .filter(a -> a.getDueDate() != null && a.getDueDate().isBefore(LocalDate.now()) && a.getProgress() < 100)
                .count();
        model.addAttribute("intarziateCount", intarziate);

        // Cautare
        if (q != null && !q.isBlank()) {
            String query = q.toLowerCase(Locale.ROOT).trim();
            activities = activities.stream()
                    .filter(a -> (a.getTitle() != null && a.getTitle().toLowerCase().contains(query)) ||
                            (a.getDescription() != null && a.getDescription().toLowerCase().contains(query)) ||
                            (a.getTags() != null && a.getTags().toLowerCase().contains(query)))
                    .collect(Collectors.toList());
        }

        // Filtrare status
        if (status != null && !status.isEmpty()) {
            activities = activities.stream()
                    .filter(a -> a.getStatus().equals(status))
                    .collect(Collectors.toList());
        }

        // Sortare: Cele gata la final, cele noi sus
        activities.sort(Comparator.comparing((Activity a) -> "FINALIZATA".equals(a.getStatus()))
                .thenComparing(Activity::getId, Comparator.reverseOrder()));

        model.addAttribute("activities", activities);
        model.addAttribute("q", q);
        model.addAttribute("status", status);

        return "activities";
    }

    @GetMapping("/activities/add")
    public String showAddForm(Model model) {
        model.addAttribute("activity", new Activity());
        return "add-activity";
    }

    @PostMapping("/activities/add")
    public String addActivity(@Valid @ModelAttribute("activity") Activity activity, BindingResult result) {
        if (result.hasErrors()) {
            // Daca sunt erori (ex: titlu prea scurt), reincarcam formularul
            return "add-activity";
        }
        activityRepository.save(activity);
        return "redirect:/activities";
    }

    @GetMapping("/activities/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Activity activity = activityRepository.findById(id).orElseThrow(() -> new ActivityNotFoundException(id));
        model.addAttribute("activity", activity);
        return "edit-activity";
    }

    @PostMapping("/activities/edit/{id}")
    public String updateActivity(@PathVariable Long id, @Valid @ModelAttribute("activity") Activity activity, BindingResult result) {
        if (result.hasErrors()) {
            // Intoarcem utilizatorul la formularul de editare pentru a vedea erorile
            return "edit-activity";
        }
        activity.setId(id);
        activityRepository.save(activity);
        return "redirect:/activities";
    }

    @PostMapping("/activities/{id}/progress")
    public String updateProgress(@PathVariable Long id, @RequestParam(required = false) Integer delta, @RequestParam(required = false) Boolean done) {
        Activity a = activityRepository.findById(id).orElseThrow(() -> new ActivityNotFoundException(id));
        if (Boolean.TRUE.equals(done)) {
            a.setProgress(100);
        } else if (delta != null) {
            a.setProgress(Math.max(0, Math.min(100, a.getProgress() + delta)));
        }
        activityRepository.save(a);
        return "redirect:/activities";
    }

    @GetMapping("/activities/delete/{id}")
    public String showDeleteConfirmation(@PathVariable Long id, Model model) {
        Activity activity = activityRepository.findById(id).orElseThrow(() -> new ActivityNotFoundException(id));
        model.addAttribute("activity", activity);
        return "confirm-delete";
    }

    @Transactional
    @PostMapping("/activities/delete/{id}")
    public String deleteActivity(@PathVariable Long id) {
        if (activityRepository.existsById(id)) {
            activityRepository.deleteById(id);
        }
        return "redirect:/activities";
    }
}