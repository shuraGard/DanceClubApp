package cz.cvut.fel.ear.sadovolePadusenko.controller;

import cz.cvut.fel.ear.sadovolePadusenko.model.User;
import cz.cvut.fel.ear.sadovolePadusenko.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    // Конструктор
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * (1) Список всех пользователей
     *     Доступен только ADMIN.
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<User> getAllUsers() {
        return userService.findAllUsers();
    }

    /**
     * (2) Получить конкретного пользователя по ID
     *     ADMIN видит всех, USER — только себя (если хотите это разделить, можно проверять).
     *     Сейчас оставим @PreAuthorize("hasRole('ADMIN')") для простоты.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> getUserById(@PathVariable("id") Integer id) {
        User user = userService.getUserById(id);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(user);
    }

    /**
     * (3) Получить текущего (залогиненного) пользователя
     *     Это для USER, чтобы увидеть свой профиль.
     */
    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<User> getCurrentUser(Principal principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        User current = userService.getUserByUsername(principal.getName());
        if (current == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(current);
    }

    /**
     * (4) Создание нового пользователя (регистрация).
     *     Разрешим всем (включая неавторизованных), если хотим публичную регистрацию.
     *     Тогда SecurityConfig должен пропускать "/api/register" или "/api/users" без аутентификации.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createUser(@RequestBody User user) {
        userService.persist(user);
    }

    /**
     * (5) Обновить пользователя.
     *     Админ может обновить любого,
     *     пользователь — только сам себя (можно сделать отдельный эндпоинт /me, см. выше).
     *     Ниже пример, что только ADMIN может обновить по ID.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updateUser(@PathVariable("id") Integer id, @RequestBody User updated) {
        User existing = userService.getUserById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        // Обновим поля
        existing.setFirstName(updated.getFirstName());
        existing.setLastName(updated.getLastName());
        existing.setUsername(updated.getUsername());
        existing.setPassword(updated.getPassword());
        userService.updateUser(existing);
        return ResponseEntity.ok().build();
    }

    /**
     * (6) Удалить пользователя
     *     Только ADMIN.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") Integer id) {
        User existing = userService.getUserById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        userService.remove(existing);
        return ResponseEntity.noContent().build();
    }
}