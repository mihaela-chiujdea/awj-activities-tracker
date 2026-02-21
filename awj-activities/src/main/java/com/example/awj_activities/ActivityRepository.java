/** Clasa pentru ActivityRepository
 * @author Chiujdea Mihaela
 * @version 12 Ianuarie 2026
 */
package com.example.awj_activities;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivityRepository extends JpaRepository<Activity, Long> {
}
