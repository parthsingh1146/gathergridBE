package com.ps.gathergridbe;

import com.ps.gathergridbe.entity.User;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import com.ps.gathergridbe.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class GathergridBeApplicationTests {
//
//    @Autowired
//    private UserRepository userRepository;
//
//    @Test
//    void contextLoads() {
//    }
//
//    @Test
//    void testFindByEmail() {
//        User user = new User(
//                "Test User",
//                "testuser@example.com",
//                "dummy-hash"
//        );
//
//        userRepository.saveAndFlush(user);
//
//        var result = userRepository.findByEmail("testuser@example.com");
//
//        assertTrue(result.isPresent());
//        assertEquals("Test User", result.get().getName());
//    }
//
//    @Test
//    void testExistsByEmail() {
//        User user = new User(
//                "Test User",
//                "exists-test@example.com",
//                "dummy-hash"
//        );
//
//        userRepository.saveAndFlush(user);
//
//        boolean exists =
//                userRepository.existsByEmail("exists-test@example.com");
//
//        System.out.println("Email exists: " + exists);
//
//        assertTrue(exists);
//        assertFalse(userRepository.existsByEmail("missing@example.com"));
//    }

}
