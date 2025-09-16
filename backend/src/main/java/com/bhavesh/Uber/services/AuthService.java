package com.bhavesh.Uber.services;

import com.bhavesh.Uber.dto.DriverDto;
import com.bhavesh.Uber.dto.SignupDto;
import com.bhavesh.Uber.dto.UserDto;
import com.bhavesh.Uber.dto.WalletDto;
import com.bhavesh.Uber.entities.Driver;
import com.bhavesh.Uber.entities.User;

public interface AuthService {

    String[] login(String email, String password);

    UserDto signup(SignupDto signupDto);

    UserDto registerAsDriver(Long userId, String vehicleId);

    String refreshToken(String refreshToken);

    UserDto getMyProfile(Long userId);

    WalletDto myWallet(Long userId);

    WalletDto addMoney(Long userId, Double amount);

    WalletDto withdrawMoney(Long userId, Double amount);
}
