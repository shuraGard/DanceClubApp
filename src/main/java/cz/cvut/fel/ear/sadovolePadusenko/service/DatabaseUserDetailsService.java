package cz.cvut.fel.ear.sadovolePadusenko.service;

import cz.cvut.fel.ear.sadovolePadusenko.dao.UserDao;
import cz.cvut.fel.ear.sadovolePadusenko.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;

import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * Сервис, который позволяет Spring Security получить пользователя из базы данных.
 */
@Service
public class DatabaseUserDetailsService implements UserDetailsService {

    private final UserDao userDao;

    public DatabaseUserDetailsService(UserDao userDao) {
        this.userDao = userDao;
    }

    /**
     * Основной метод: Spring Security вызывает loadUserByUsername("..."),
     * когда к нам приходит запрос с логином "..." и паролем.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Ищем пользователя в базе через UserDao
        User user = userDao.findByUsername(username);
        if (user == null) {
            // Если нет, выбрасываем исключение
            throw new UsernameNotFoundException("User not found: " + username);
        }

        // Допустим, поле role = ADMIN, USER, GUEST
        // Spring Security требует "ROLE_ADMIN", "ROLE_USER" и т.д.
        // Если user.getRole().toString() уже вернёт "ROLE_ADMIN", то всё ок;
        // Если вернёт просто "ADMIN", нужно вручную добавить "ROLE_"
        String roleString = user.getRole().toString();
        // Если user.getRole() == Role.ADMIN, toString() может вернуть "ROLE_ADMIN" или "ADMIN" — зависит от вашей enum'ы.
        // Предположим, что ваш Role.ADMIN возвращает "ROLE_ADMIN" (судя по коду enum у вас действительно "ADMIN("ROLE_ADMIN")").

        GrantedAuthority authority = new SimpleGrantedAuthority(roleString);

        // Возвращаем объект, понятный Spring Security:
        // - username
        // - password (BCrypt-хэш, который уже лежит в user.getPassword())
        // - список GrantedAuthority
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())  // ожидается, что здесь у вас уже BCrypt-хэш
                .authorities(Collections.singletonList(authority))
                .build();
    }
}
