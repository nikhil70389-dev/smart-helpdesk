package com.helpdesk.smarthelpdesk.controller;

import com.helpdesk.smarthelpdesk.dto.LogInRequest;
import com.helpdesk.smarthelpdesk.dto.UserRequest;
import com.helpdesk.smarthelpdesk.dto.UserResponse;
import com.helpdesk.smarthelpdesk.dto.UserUpdateRequest;
import com.helpdesk.smarthelpdesk.entity.User;
import com.helpdesk.smarthelpdesk.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.ArrayList;
import java.util.List;

@RestController
public class UserController {

   private final UserService userService;
   private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;

    public UserController(UserService userService, AuthenticationManager authenticationManager, SecurityContextRepository securityContextRepository) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
    }

    @GetMapping("/api/csrf")
    public CsrfToken getCsrfToken(CsrfToken csrfToken) {
        return csrfToken;
    }

    @PostMapping("/api/users/register")
    public ResponseEntity<UserResponse> registerUser(@RequestBody @Valid UserRequest userRequest){  // @RequestBody is telling spring to convert the incoming json into UserRequest object
        String userName = userRequest.getUserName();
        String email = userRequest.getEmail();
        String password = userRequest.getPassword();

        User user =  userService.createUser(userName, email, password);

        UserResponse userResponse = userEntityToUserResponseConverter(user);

        return ResponseEntity.status(HttpStatus.CREATED).body(userResponse);
    }

    @GetMapping("/api/users/{userId}")
    public ResponseEntity<UserResponse> findUserByIdController(@PathVariable("userId") Long userId){
        User user = userService.findUserById(userId);

        if(user == null)return ResponseEntity.notFound().build();

        UserResponse userResponse = userEntityToUserResponseConverter(user);

        return ResponseEntity.ok(userResponse);
    }

    @GetMapping("/api/users")
    public ResponseEntity<List<UserResponse>>  findAllUsers(){
        List<UserResponse> userResponseList = new ArrayList<>();
        List<User> userList = userService.findAllUsers();
        for(User user : userList){
            userResponseList.add(userEntityToUserResponseConverter(user));
        }

        return ResponseEntity.ok(userResponseList);
    }

    @PutMapping("/api/users/{userId}")
    public ResponseEntity<UserResponse> updateUserinfo(
            @PathVariable("userId") Long userId,
            @Valid @RequestBody UserUpdateRequest userUpdateRequest) {

            User user = userService.updateUser(userId, userUpdateRequest.getNewUserName(), userUpdateRequest.getNewEmail());
            if(user == null) return ResponseEntity.notFound().build();
            UserResponse userResponse = userEntityToUserResponseConverter(user);
            return ResponseEntity.ok(userResponse);
    }

    @DeleteMapping("/api/users/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable("userId") Long userId){
        boolean isDeleted = userService.deleteUser(userId);
        if(!isDeleted) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/users/login")
    public ResponseEntity<Void> userLogIn(@RequestBody @Valid LogInRequest logInRequest,
                                                              HttpServletRequest request,
                                                              HttpServletResponse response){
        String email = logInRequest.getEmail();
        String password = logInRequest.getPassword();
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password)
            );
            SecurityContext securityContext = SecurityContextHolder.createEmptyContext();

            securityContext.setAuthentication(authentication);

            SecurityContextHolder.setContext(securityContext);

            securityContextRepository.saveContext(
                    securityContext, request, response
            );
        }
        catch (AuthenticationException exception){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.ok().build();
    }

    @PostMapping("/api/users/logout")
    public ResponseEntity<Void> logoutController(HttpServletRequest request){
         HttpSession session = request.getSession(false);
         if(session != null) session.invalidate();
         SecurityContextHolder.clearContext();
         return ResponseEntity.ok().build();
    }

    private UserResponse userEntityToUserResponseConverter(User user){
                      return  new UserResponse(
                                                 user.getUserId(),
                                                 user.getUserName(),
                                                 user.getEmail(),
                                                 user.getRole()
                                        );
    }

    @GetMapping("/api/users/me")
    public ResponseEntity<UserResponse> userProfile(){
       User user = retrieveCurrentUserFromAuthentication();
       if(user == null) return ResponseEntity.notFound().build();
       UserResponse userResponse =  userEntityToUserResponseConverter(user);
       return ResponseEntity.ok(userResponse);
    }

    private User retrieveCurrentUserFromAuthentication(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication == null) return null;
        String email = authentication.getName();
        if(email == null) return null;
        return userService.findUserByEmail(email);
    }
}
