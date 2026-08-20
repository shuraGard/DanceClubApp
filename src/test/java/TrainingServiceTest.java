import cz.cvut.fel.ear.sadovolePadusenko.App;
import cz.cvut.fel.ear.sadovolePadusenko.model.Group;
import cz.cvut.fel.ear.sadovolePadusenko.model.Training;
import cz.cvut.fel.ear.sadovolePadusenko.model.User;
import cz.cvut.fel.ear.sadovolePadusenko.service.GroupService;
import cz.cvut.fel.ear.sadovolePadusenko.service.TrainingService;
import cz.cvut.fel.ear.sadovolePadusenko.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = App.class)
@ActiveProfiles("test")
@Transactional
class TrainingServiceTest {

    @Autowired
    private TrainingService trainingService;

    @Autowired
    private UserService userService;

    @Autowired
    private GroupService groupService;

    @Test
    void testSignUpUserForTraining() {
        // Create and persist a group
        Group group = new Group();
        group.setGroupName("Test Group");
        group.setDanceStyle("Salsa");
        groupService.persist(group);

        // Create and persist a training
        Training training = new Training();
        training.setCapacity(10);
        training.setDateAndTime(LocalDateTime.now().plusDays(1));
        training.setGroup(group); // Set the group
        trainingService.persist(training);

        // Create and persist a user
        User user = new User();
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setUsername("johndoe");
        user.setPassword("password");
        userService.persist(user);

        // Sign up the user for the training
        boolean result = trainingService.signUpUser(training.getId(), "johndoe");
        assertTrue(result);

        // Verify that the user was added to the training
        Training updatedTraining = trainingService.find(training.getId());
        assertEquals(1, updatedTraining.getUsers().size());
    }

    @Test
    void testUnsubscribeUserTooLate() {
        // Create and persist a group
        Group group = new Group();
        group.setGroupName("Test Group");
        group.setDanceStyle("Salsa");
        groupService.persist(group);

        // Create and persist a training
        Training training = new Training();
        training.setCapacity(10);
        training.setDateAndTime(LocalDateTime.now().plusHours(4));
        training.setGroup(group); // Set the group
        trainingService.persist(training);

        // Create and persist a user
        User user = new User();
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setUsername("johndoe");
        user.setPassword("password");
        userService.persist(user);

        // Sign up the user for the training
        trainingService.signUpUser(training.getId(), "johndoe");

        // Attempt to unsubscribe too late
        boolean result = trainingService.unsubscribeUser(training.getId(), "johndoe");
        assertFalse(result); // Should fail as it's too late to unsubscribe
    }
}