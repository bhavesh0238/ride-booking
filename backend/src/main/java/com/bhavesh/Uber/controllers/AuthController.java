package com.bhavesh.Uber.controllers;

import com.bhavesh.Uber.dto.*;
import com.bhavesh.Uber.services.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;

@RestController
//@CrossOrigin
@CrossOrigin(
        origins = {"http://localhost:5173", "https://preview--ride-connectivity-hub.lovable.app"},
        allowCredentials = "true",
        allowedHeaders = "*"
)

@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    @PostMapping("/signup")
    ResponseEntity<UserDto> signUp(@RequestBody SignupDto signupDto) {
        return new ResponseEntity<>(authService.signup(signupDto), HttpStatus.CREATED);
    }

    @PostMapping("/registerAsDriver/{userId}")
    ResponseEntity<UserDto> registerAsDriver(@PathVariable Long userId, @RequestBody RegisterAsDriverDto registerAsDriverDto) {
        return ResponseEntity.ok(authService.registerAsDriver(userId,
                registerAsDriverDto.getVehicleId()));
    }

    @GetMapping("/myWallet/{userId}")
    ResponseEntity<WalletDto> myWallet(@PathVariable Long userId)
    {
        return ResponseEntity.ok(authService.myWallet(userId));
    }

    @GetMapping("/getMyProfile/{userId}")
    ResponseEntity<UserDto> getMyProfile(@PathVariable Long userId)
    {
        return ResponseEntity.ok(authService.getMyProfile(userId));
    }

    @PostMapping("/addMoney/{userId}")
    ResponseEntity<WalletDto> addMoney(@PathVariable Long userId, @RequestBody AddAndWithdrawDto addAndWithdrawDto)
    {
        return ResponseEntity.ok(authService.addMoney(userId,addAndWithdrawDto.getAmount()));
    }

    @PostMapping("/withdrawMoney/{userId}")
    ResponseEntity<WalletDto> withdrawMoney(@PathVariable Long userId, @RequestBody AddAndWithdrawDto addAndWithdrawDto)
    {
        return ResponseEntity.ok(authService.withdrawMoney(userId,addAndWithdrawDto.getAmount()));
    }

    @PostMapping("/login")
    ResponseEntity<LoginResponseDto> login(@RequestBody LoginRequestDto loginRequestDto,
                                           HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) {
        String[] tokens = authService.login(loginRequestDto.getEmail(), loginRequestDto.getPassword());

        Cookie cookie = new Cookie("token", tokens[1]);
        cookie.setHttpOnly(true);

        httpServletResponse.addCookie(cookie);

        return ResponseEntity.ok(new LoginResponseDto(tokens[0]));
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponseDto> refresh(HttpServletRequest request) {
        String refreshToken = Arrays.stream(request.getCookies()).
                filter(cookie -> "refreshToken".equals(cookie.getName()))
                .findFirst()
                .map(Cookie::getValue)
                .orElseThrow(() -> new AuthenticationServiceException("Refresh token not found inside the Cookies"));

        String accessToken = authService.refreshToken(refreshToken);

        return ResponseEntity.ok(new LoginResponseDto(accessToken));
    }

}
