import cz.cvut.fel.ear.sadovolePadusenko.App;
import cz.cvut.fel.ear.sadovolePadusenko.dao.UserDao;
import cz.cvut.fel.ear.sadovolePadusenko.model.Subscription;
import cz.cvut.fel.ear.sadovolePadusenko.model.User;
import cz.cvut.fel.ear.sadovolePadusenko.service.UserService;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = App.class)
@ActiveProfiles("test") // Указывает использовать application-test.properties
@Transactional
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserDao userDao;

    @Test
    void testPersistUser() {
        User user = new User();
        user.setFirstName("Test");
        user.setLastName("User");
        user.setUsername("testuser");
        user.setPassword("password");

        userService.persist(user);

        User savedUser = userDao.findByUsername("testuser");
        assertNotNull(savedUser);
        assertEquals("Test", savedUser.getFirstName());
    }

    @Test
    void testHasActiveSubscription() {
        User user = new User();
        user.setFirstName("Test");
        user.setLastName("User");
        user.setUsername("testuser");
        user.setPassword("password");

        Subscription subscription = new Subscription();
        subscription.setStartDate(LocalDate.now());
        subscription.setEndDate(LocalDate.now().plusDays(30));
        subscription.setOwner(user);

        user.setSubscriptions(List.of(subscription));
        userService.persist(user);

        assertTrue(userService.hasActiveSubscription(user));
    }
}

