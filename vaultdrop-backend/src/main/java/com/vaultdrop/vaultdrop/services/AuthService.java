package com.vaultdrop.vaultdrop.services;

import com.vaultdrop.vaultdrop.exception.AuthenticationException;
import com.vaultdrop.vaultdrop.exception.UserAlreadyExistsException;
import com.vaultdrop.vaultdrop.model.dto.AuthResponseDTO;
import com.vaultdrop.vaultdrop.model.dto.LoginRequestDTO;
import com.vaultdrop.vaultdrop.model.dto.RegisterRequestDTO;
import com.vaultdrop.vaultdrop.model.entity.RefreshToken;
import com.vaultdrop.vaultdrop.model.entity.Users;
import com.vaultdrop.vaultdrop.repo.RefreshTokenRepo;
import com.vaultdrop.vaultdrop.repo.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.catalina.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private static final int ACCESS_TOKEN_EXPIRY_MINUTES = 900;
    private final RefreshTokenRepo refreshTokenRepo;

    @Transactional
    public String register (RegisterRequestDTO registerRequestDTO){

        if (userRepository.findByUsername(registerRequestDTO.getUsername()).isPresent()){
            throw new UserAlreadyExistsException("User is already Exists "+registerRequestDTO.getUsername());
        }

        if (userRepository.findByEmail(registerRequestDTO.getEmail()).isPresent()){
            throw new UserAlreadyExistsException("This Email Already Registered"+registerRequestDTO.getEmail());
        }

        Users users = new Users();
        users.setUsername(registerRequestDTO.getUsername());
        users.setPassword(passwordEncoder.encode(registerRequestDTO.getPassword()));
        users.setEmail(registerRequestDTO.getEmail());
        userRepository.save(users);
        return "User Registered Successfully. User Name:"+users.getUsername()+" Email:"+users.getEmail();

    }

    public AuthResponseDTO login (LoginRequestDTO loginRequestDTO){
        Users users = userRepository.findByUsername(loginRequestDTO.getUsername()).orElseThrow(()->new AuthenticationException("Invalid username or password"));

        if (!passwordEncoder.matches(loginRequestDTO.getPassword(),users.getPassword())){
            throw new AuthenticationException("Wrong Username or password");
        }

        String token = jwtService.generateAccessToken(loginRequestDTO.getUsername());
        String refreshToken = jwtService.generateRefreshToken(loginRequestDTO.getUsername());

        refreshTokenService.createRefreshToken(users,refreshToken);

        return new AuthResponseDTO(token,users.getUsername(),refreshToken,ACCESS_TOKEN_EXPIRY_MINUTES);
    }

    @Transactional
    public AuthResponseDTO refreshAccessToken (String refreshToken){
        RefreshToken refreshTokenDetails = refreshTokenRepo.findByToken(refreshToken).orElseThrow(()->new AuthenticationException("Invalid refresh token"));
        Users user = refreshTokenDetails.getUser();

        String newAccessToken = jwtService.generateAccessToken(user.getUsername());

        return new AuthResponseDTO(newAccessToken, user.getUsername(), refreshToken,ACCESS_TOKEN_EXPIRY_MINUTES);
    }

    @Transactional
    public void logout(String refreshToken){
        refreshTokenService.revokeRefreshToken(refreshToken);
    }

}
