package com.bigbasket.controller;

import com.bigbasket.modal.AppUser;
import com.bigbasket.security.JwtUtil;
import com.bigbasket.security.UserRepository;
import com.bigbasket.util.LoginRequest;
import com.bigbasket.util.RegisterRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    @Autowired
    private AuthenticationManager authManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository repo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public Map<String,String> login(@RequestBody LoginRequest req){

        Authentication auth=authManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        req.getUsername(),req.getPassword()));

        return repo.findByUsername(req.getUsername()).map(appUser -> {
            String token=jwtUtil.generateToken(
                    appUser.getUsername());
            return Map.of("token",token,"role",appUser.getRole(),"username", appUser.getUsername());
        }).orElse(Map.of());

    }
    @PostMapping("/register")
    public AppUser register(@RequestBody RegisterRequest req){

        Optional<AppUser> existingUser = repo.findByUsername(req.getUsername());

        if(existingUser.isPresent()){
            throw new RuntimeException("User already exists");
        }

        AppUser user = new AppUser();
        user.setUsername(req.getUsername());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRole(req.getRole());

        return repo.save(user);
    }

}

