package com.vaultdrop.vaultdrop.services;

import com.vaultdrop.vaultdrop.repo.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
@AllArgsConstructor
public class CustomUserDetailService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username)throws UsernameNotFoundException{
        var user = userRepository.findByUsername(username).orElseThrow(()-> new UsernameNotFoundException("User not found"+username));
        return new User(user.getUsername(),user.getPassword(),new ArrayList<>());
    }



}
