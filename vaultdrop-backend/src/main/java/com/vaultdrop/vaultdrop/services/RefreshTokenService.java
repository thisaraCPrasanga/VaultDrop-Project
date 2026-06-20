package com.vaultdrop.vaultdrop.services;

import com.vaultdrop.vaultdrop.exception.AuthenticationException;
import com.vaultdrop.vaultdrop.model.dto.AuthResponseDTO;
import com.vaultdrop.vaultdrop.model.entity.RefreshToken;
import com.vaultdrop.vaultdrop.model.entity.Users;
import com.vaultdrop.vaultdrop.repo.RefreshTokenRepo;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final JwtService jwtService;
    private final RefreshTokenRepo refreshTokenRepo;

    @Transactional
    public RefreshToken createRefreshToken(Users users,String tokenValue){
        refreshTokenRepo.deleteByUserId(users.getId());

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(tokenValue);
        refreshToken.setUser(users);
        refreshToken.setExpiryDate(LocalDateTime.now().plusDays(7));
        refreshToken.setRevoked(false);

        return refreshTokenRepo.save(refreshToken);

    }

    @Transactional
    public RefreshToken verifyRefreshToken(String tokenValue){
        RefreshToken refreshToken = refreshTokenRepo.findByToken(tokenValue).orElseThrow(()->new AuthenticationException("Refresh token not found"));

        if (refreshToken.isRevoked()){
            throw new AuthenticationException("Refresh token is already revoked");
        }

        if (refreshToken.getExpiryDate().isBefore(LocalDateTime.now())){
            throw new AuthenticationException("Refresh token is expired");
        }

        if (!jwtService.validateToken(refreshToken.getToken())){
            throw new AuthenticationException("Invalid token");
        }

        return refreshToken;
    }

    @Transactional
    public void revokeRefreshToken(String tokenValue){
        refreshTokenRepo.findByToken(tokenValue).ifPresent(token->{
            token.setRevoked(true);
        refreshTokenRepo.save(token);});
    }

    @Transactional
    public void revokedAllUserTokens(Long userId){
        refreshTokenRepo.deleteByUserId(userId);
    }
}
