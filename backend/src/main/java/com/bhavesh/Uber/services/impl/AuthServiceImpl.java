package com.bhavesh.Uber.services.impl;

import com.bhavesh.Uber.dto.DriverDto;
import com.bhavesh.Uber.dto.SignupDto;
import com.bhavesh.Uber.dto.UserDto;
import com.bhavesh.Uber.dto.WalletDto;
import com.bhavesh.Uber.entities.Driver;
import com.bhavesh.Uber.entities.User;
import com.bhavesh.Uber.entities.enums.Role;
import com.bhavesh.Uber.entities.enums.TransactionMethod;
import com.bhavesh.Uber.exceptions.ResourceNotFoundException;
import com.bhavesh.Uber.exceptions.RuntimeConflictException;
import com.bhavesh.Uber.repositories.UserRepository;
import com.bhavesh.Uber.security.JWTService;
import com.bhavesh.Uber.services.AuthService;
import com.bhavesh.Uber.services.DriverService;
import com.bhavesh.Uber.services.RiderService;
import com.bhavesh.Uber.services.WalletService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

import static com.bhavesh.Uber.entities.enums.Role.DRIVER;
import static com.bhavesh.Uber.entities.enums.Role.RIDER;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final RiderService riderService;
    private final WalletService walletService;
    private final DriverService driverService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JWTService jwtService;

    @Override
    public String[] login(String email, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );

        User user = (User) authentication.getPrincipal();

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return new String[]{accessToken, refreshToken};
    }

    @Override
    @Transactional
    public UserDto signup(SignupDto signupDto) {
        User user = userRepository.findByEmail(signupDto.getEmail()).orElse(null);
        if(user != null)
            throw new RuntimeConflictException("Cannot signup, User already exists with email "+signupDto.getEmail());

        User mappedUser = modelMapper.map(signupDto, User.class);

        mappedUser.setPassword(passwordEncoder.encode(mappedUser.getPassword()));
        mappedUser.setRoles(Set.of(RIDER));
        mappedUser.setAvailable(false);
        mappedUser.setOverallRating(0.0);
        User savedUser = userRepository.save(mappedUser);

        riderService.createNewRider(savedUser);
        walletService.createNewWallet(savedUser);

        return modelMapper.map(savedUser, UserDto.class);
    }

    @Override
    public UserDto registerAsDriver(Long userId, String vehicleId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id "+userId));

        if(user.getRoles().contains(DRIVER))
            throw new RuntimeConflictException("User with id "+userId+" is already a Driver");

        user.getRoles().add(DRIVER);
        user.setAvailable(true);
        user.setVehicleId(vehicleId);
        User savedUser = userRepository.save(user);

        driverService.createNewDriver(savedUser, vehicleId);

        return modelMapper.map(savedUser, UserDto.class);
    }

    @Override
    public String refreshToken(String refreshToken) {
        Long userId = jwtService.getUserIdFromToken(refreshToken);
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found " +
                "with id: "+userId));

        return jwtService.generateAccessToken(user);
    }

    @Override
    public UserDto getMyProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id "+userId));
        return modelMapper.map(user,UserDto.class);
    }

    @Override
    public WalletDto myWallet(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id "+userId));
        return modelMapper.map(walletService.findByUser(user),WalletDto.class);
    }

    @Override
    public WalletDto addMoney(Long userId, Double amount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id "+userId));
        return modelMapper.map(walletService.addMoneyToWallet(user,amount,null, TransactionMethod.BANKING), WalletDto.class);
    }

    @Override
    public WalletDto withdrawMoney(Long userId, Double amount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id "+userId));
        return modelMapper.map(walletService.deductMoneyFromWallet(user,amount,null, TransactionMethod.BANKING), WalletDto.class);
    }
}