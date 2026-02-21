/** Clasa pentru Activity
 * @author Chiujdea Mihaela
 * @version 12 Ianuarie 2026
 */
package com.example.awj_activities;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "activity")
public class Activity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Titlul este obligatoriu.")
    @Size(min = 3, max = 60, message = "Titlul trebuie sa aiba intre 3 si 60 de caractere.")
    @Column(nullable = false, length = 60)
    private String title;

    @NotBlank(message = "Descrierea este obligatorie.")
    @Size(min = 5, max = 255, message = "Descrierea trebuie sa aiba intre 5 si 255 de caractere.")
    @Column(nullable = false)
    private String description;

    @Min(value = 0, message = "Progresul nu poate fi mai mic decat 0%.")
    @Max(value = 100, message = "Progresul nu poate depasi 100%.")
    @Column(nullable = false)
    private int progress = 0;

    @Size(max = 100, message = "Campul tag-uri poate avea maxim 100 de caractere.")
    private String tags;

    private String status;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @FutureOrPresent(message = "Deadline-ul nu poate fi in trecut.")
    private LocalDate dueDate;

    public Activity() {}

    @PrePersist
    @PreUpdate
    public void updateStatus() {
        if (progress == 100) {
            status = "FINALIZATA";
        } else if (progress > 0) {
            status = "IN_DESFASURARE";
        } else {
            status = "PLANIFICATA";
        }
    }

    public List<String> getTagsList() {
        if (tags == null || tags.isBlank()) return List.of();
        return Arrays.stream(tags.split("[,\\s]+"))
                .filter(t -> !t.isBlank())
                .map(String::trim)
                .collect(Collectors.toList());
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getProgress() { return progress; }
    public void setProgress(int progress) { this.progress = progress; }
    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
}