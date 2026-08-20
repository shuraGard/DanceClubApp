package cz.cvut.fel.ear.sadovolePadusenko.controller;

import cz.cvut.fel.ear.sadovolePadusenko.model.User;
import cz.cvut.fel.ear.sadovolePadusenko.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public")
public class PublicRegistrationController {

    private final UserService userService;

    public PublicRegistrationController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Открытая регистрация - любой может вызвать.
     */
    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody User user) {
        // Игнорируем, если user.role != null, принудительно ставим ROLE_USER
        user.setRole(null);
        // userService сам установит user.setRole(Constants.DEFAULT_ROLE)
        userService.persist(user);
        return ResponseEntity.ok("Пользователь зарегистрирован!");
    }
}
