//package com.yair_omer.ex4.servicematch.security;
//
//import com.yair_omer.ex4.servicematch.model.User;
//import com.yair_omer.ex4.servicematch.repo.UserRepository;
//import org.springframework.security.core.GrantedAuthority;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.core.userdetails.*;
//import org.springframework.stereotype.Service;
//
//import java.util.*;
//
//@Service
//public class LegacyAwareUserDetailsService implements UserDetailsService {
//
//    private final UserRepository users;
//
//    public LegacyAwareUserDetailsService(UserRepository users) {
//        this.users = users;
//    }
//
//    @Override
//    public UserDetails loadUserByUsername(String input) throws UsernameNotFoundException {
//        String raw = input == null ? "" : input.trim().toLowerCase();
//        String email = raw.contains("@") ? raw : mapLegacyToEmail(raw); // admin -> admin@example.com
//
//        User u = users.findByEmailIgnoreCase(email)
//                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
//
//        GrantedAuthority auth = new SimpleGrantedAuthority("ROLE_" + u.getRole());
//        return org.springframework.security.core.userdetails.User
//                .withUsername(u.getEmail()) // principal name = email
//                .password(u.getPassword())
//                .authorities(auth)
//                .accountExpired(false).accountLocked(false)
//                .credentialsExpired(false).disabled(false)
//                .build();
//    }
//
//    private String mapLegacyToEmail(String legacy) {
//        Map<String, String> map = new HashMap<>();
//        map.put("admin",    "admin@example.com");
//        map.put("seeker",   "seeker@example.com");
//        map.put("provider", "provider@example.com");
//        return map.getOrDefault(legacy, legacy);
//    }
//}
