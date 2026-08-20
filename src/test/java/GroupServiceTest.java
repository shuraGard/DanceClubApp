import cz.cvut.fel.ear.sadovolePadusenko.App;
import cz.cvut.fel.ear.sadovolePadusenko.dao.GroupDao;
import cz.cvut.fel.ear.sadovolePadusenko.model.Group;
import cz.cvut.fel.ear.sadovolePadusenko.model.Training;
import cz.cvut.fel.ear.sadovolePadusenko.model.User;
import cz.cvut.fel.ear.sadovolePadusenko.service.GroupService;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(classes = App.class)
@ActiveProfiles("test")
@Transactional
class GroupServiceTest {

    @Autowired
    private GroupService groupService;

    @Autowired
    private GroupDao groupDao;

    @Test
    void testCreateGroup() {
        Group group = new Group();
        group.setGroupName("Salsa");
        group.setDanceStyle("Latin");

        groupService.persist(group);

        Group savedGroup = groupDao.findByName("Salsa").get(0);
        assertNotNull(savedGroup);
        assertEquals("Latin", savedGroup.getDanceStyle());
    }

    @Test
    void testGetAllParticipants() {
        Group group = new Group();
        group.setGroupName("Salsa");
        group.setDanceStyle("Latin");

        User user1 = new User();
        user1.setFirstName("User1");
        user1.setUsername("user1");

        User user2 = new User();
        user2.setFirstName("User2");
        user2.setUsername("user2");

        Training training = new Training();
        training.setCapacity(10);
        training.setDateAndTime(LocalDateTime.now().plusDays(1));
        training.setGroup(group);
        training.setUsers(List.of(user1, user2));

        group.setTrainings(List.of(training));

        groupService.persist(group);

        List<User> participants = groupService.getAllParticipants(group.getId());
        assertEquals(2, participants.size());
    }
}

