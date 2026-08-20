package cz.cvut.fel.ear.sadovolePadusenko.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Публичная информация, доступная гостям без авторизации.
 */
@RestController
@RequestMapping("/api/public")
public class PublicController {


    @GetMapping("/info")
    public String getClubInfo() {
        return """
               Добро пожаловать в наш танцевальный клуб!
               - Мы предлагаем различные направления танцев
               - Расписание занятий доступно на /api/public/schedule
               """;
    }

    /**
     * Пример расписания или предстоящих событий, доступных гостям.
     */
    @GetMapping("/schedule")
    public String getSchedule() {

        return """
               {
                 "events": [
                   {"date": "2025-01-12", "name": "Открытый урок сальсы"},
                   {"date": "2025-01-15", "name": "Вечеринка в клубе"}
                 ]
               }
               """;
    }

}
