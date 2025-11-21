package com.iset.projet_integration.Repository;

import com.iset.projet_integration.Entities.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface UserRepository extends MongoRepository<User, String> {
    User findByEmail(String email);
    List<User> findByRole(User.Role role);
}