/** Clasa pentru ActivityNotFoundException
 * @author Chiujdea Mihaela
 * @version 12 Ianuarie 2026
 */
package com.example.awj_activities;

public class ActivityNotFoundException extends RuntimeException {
    public ActivityNotFoundException(Long id) {
        super("Activitatea cu id=" + id + " nu a fost găsită.");
    }
}
