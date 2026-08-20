package Dao;

import cz.cvut.fel.ear.sadovolePadusenko.App;
import cz.cvut.fel.ear.sadovolePadusenko.dao.UserDao;
import cz.cvut.fel.ear.sadovolePadusenko.model.User;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = App.class)
@ActiveProfiles("test")
@Transactional
class BaseDaoTest {

    @Autowired
    private UserDao userDao;

    @Test
    void testPersistAndFind() {
        User user = new User();
        user.setFirstName("Alice");
        user.setLastName("Wonderland");
        user.setUsername("alice");
        user.setPassword("password");

        userDao.persist(user);

        User foundUser = userDao.find(user.getId());
        assertNotNull(foundUser);
        assertEquals("Alice", foundUser.getFirstName());
    }

    @Test
    void testUpdate() {
        User user = new User();
        user.setFirstName("Bob");
        user.setLastName("Builder");
        user.setUsername("bob");
        user.setPassword("password");

        userDao.persist(user);

        user.setLastName("Updated");
        User updatedUser = userDao.update(user);

        assertEquals("Updated", updatedUser.getLastName());
    }

    @Test
    void testRemove() {
        User user = new User();
        user.setFirstName("Charlie");
        user.setLastName("Brown");
        user.setUsername("charlie");
        user.setPassword("password");

        userDao.persist(user);
        userDao.remove(user);

        assertFalse(userDao.exists(user.getId()));
    }
}
