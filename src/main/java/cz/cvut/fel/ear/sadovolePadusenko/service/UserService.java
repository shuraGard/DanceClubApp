package cz.cvut.fel.ear.sadovolePadusenko.service;


import cz.cvut.fel.ear.sadovolePadusenko.dao.UserDao;
import cz.cvut.fel.ear.sadovolePadusenko.exception.UsernameAlreadyExistsException;
import cz.cvut.fel.ear.sadovolePadusenko.model.Payment;
import cz.cvut.fel.ear.sadovolePadusenko.model.Subscription;
import cz.cvut.fel.ear.sadovolePadusenko.model.User;
import cz.cvut.fel.ear.sadovolePadusenko.util.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
public class UserService {

    private final UserDao dao;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserDao dao, PasswordEncoder passwordEncoder) {
        this.dao = dao;
        this.passwordEncoder = passwordEncoder;
    }

    // Создать нового пользователя
    @Transactional
    public void persist(User user) {
        Objects.requireNonNull(user);

        // Сначала проверить, не существует ли уже пользователь с таким username
        if (exists(user.getUsername())) {
            throw new UsernameAlreadyExistsException("Username " + user.getUsername() + " is already taken");
        }

        // Кодируем пароль
        user.encodePassword(passwordEncoder);

        if (user.getRole() == null) {
            user.setRole(Constants.DEFAULT_ROLE); // например, Role.USER
        }

        dao.persist(user);
    }

    // Найти пользователя по ID
    @Transactional(readOnly = true)
    public User getUserById(Integer id) {
        return dao.find(id);
    }

    // Найти пользователя по username
    @Transactional(readOnly = true)
    public User getUserByUsername(String username) {
        return dao.findByUsername(username);
    }

    // Выдать всех пользователей (ADMIN)
    @Transactional(readOnly = true)
    public List<User> findAllUsers() {
        return dao.findAll();
    }

    // Обновить пользователя (с повторным кодированием пароля)
    @Transactional
    public void updateUser(User user) {
        // Если пользователь поменял пароль, нужно перекодировать
        user.encodePassword(passwordEncoder);
        dao.update(user);
    }

    // Удалить пользователя
    @Transactional
    public void remove(User user) {
        dao.remove(user);
    }

    // Проверить, что существует пользователь с таким именем (для SystemInitializer)
    @Transactional(readOnly = true)
    public boolean exists(String username) {
        return dao.findByUsername(username) != null;
    }

    // Пример проверки подписки
    public boolean hasActiveSubscription(User user) {
        for (Subscription subscription : user.getSubscriptions()) {
            if (subscription.getEndDate().isAfter(LocalDate.now())) {
                return true;
            }
        }
        return false;
    }
}