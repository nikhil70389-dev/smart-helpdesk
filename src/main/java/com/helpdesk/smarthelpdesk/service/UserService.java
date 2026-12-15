package com.helpdesk.smarthelpdesk.service;

import com.helpdesk.smarthelpdesk.entity.User;
import com.helpdesk.smarthelpdesk.enums.UserRole;
import com.helpdesk.smarthelpdesk.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;


    public UserService(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User createUser(String userName, String email, String password){

        if(userName == null || userName.isBlank()) throw new IllegalArgumentException("User name cannot be empty");
        if(password == null || password.isBlank()) throw new IllegalArgumentException("Password cannot be empty");
        if(findUserByEmail(email) != null) throw new IllegalArgumentException("Email already registered");

        String encodedPassword =  passwordEncoder.encode(password);

        User user = new User(userName, email, encodedPassword, UserRole.CUSTOMER);
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User findUserByEmail(String email){
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }
        return userRepository.findUserByEmail(email).orElse(null);
    }

    @Transactional(readOnly = true)
    public User findUserById(Long userId){
        if(userId == null) return null;
        return userRepository.findById(userId).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<User> findAllUsers(){
        return userRepository.findAll();
    }

   @Transactional
    public User updateUser(Long userId, String newUserName, String newEmail){
        // retrieve the user
        User user = findUserById(userId);
        // validating the search query result
        if(user == null) return null;
        // basic validation and update the info
        if(newUserName == null || newUserName.isBlank()) return null;
        if(newEmail == null || newEmail.isBlank()) return null;

        user.setUserName(newUserName);
        user.setEmail(newEmail);
        // save the updated record
        return userRepository.save(user);
    }

    @Transactional
    public boolean deleteUser(Long userId){
        if(userId == null) return false;
        if(userRepository.existsById(userId)){
            userRepository.deleteById(userId);  // since our users table is connected with tickets table hence on deleting a user record from users will trigger deletion og userId from tickets as foreign key and we have used ON DELETE SET NULL constrain in case userID is deleted in that field
            return true;
        }
        return false;
    }

    @Transactional(readOnly = true)
    public boolean verifyUser(String email, String password){
        // basic validation of method arguments
        if(email == null || email.isBlank()) return false;
        if(password == null || password.isBlank()) return false;
        // find user by email,
        User user = findUserByEmail(email);
        if(user == null) return false;
        // if user exist then match the password with stored password hash
        String hashcodePassword = user.getPassword();
        return passwordEncoder.matches(password, hashcodePassword);
    }
}
