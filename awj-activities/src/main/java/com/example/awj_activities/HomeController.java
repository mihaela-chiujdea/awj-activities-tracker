/** Clasa pentru HomeController
 * @author Chiujdea Mihaela
 * @version 12 Ianuarie 2026
 */
package com.example.awj_activities;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "index";
    }
}
